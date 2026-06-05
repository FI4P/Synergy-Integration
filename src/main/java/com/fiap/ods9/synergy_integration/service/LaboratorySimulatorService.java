package com.fiap.ods9.synergy_integration.service;

import com.fiap.ods9.synergy_integration.dto.AuthRequestDTO;
import com.fiap.ods9.synergy_integration.dto.AuthResponseDTO;
import com.fiap.ods9.synergy_integration.dto.ReadingPayloadDTO;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
public class LaboratorySimulatorService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String CORE_API_URL = "http://localhost:8080/api/v1";

    // Executa automaticamente a cada 30 segundos (30000 ms)
    @Scheduled(fixedRate = 30000)
    public void simulateEquipmentReading() {
        System.out.println("\n[SISTEMA DE INTEGRAÇÃO] Iniciando processamento de nova amostra...");

        try {
            // 1. Obtém o Token de Autenticação
            String token = authenticateAndGetToken();

            // 2. Gera dados simulados de um analisador hematológico
            ReadingPayloadDTO payload = generateFakeReading();

            // 3. Envia os dados para a API Principal com a estratégia de Retry
            sendDataToCoreApi(payload, token);

        } catch (Exception e) {
            System.err.println("[ERRO CRÍTICO] Falha na integração: " + e.getMessage());
        }
    }

    private String authenticateAndGetToken() {
        AuthRequestDTO authRequest = new AuthRequestDTO("admin_health", "fiap123");

        ResponseEntity<AuthResponseDTO> response = restTemplate.postForEntity(
                CORE_API_URL + "/auth/login",
                authRequest,
                AuthResponseDTO.class
        );

        if ((response.getStatusCode() == HttpStatus.OK) && (response.getBody() != null)) {
            return response.getBody().token();
        }
        throw new RuntimeException("Não foi possível autenticar na API Core.");
    }

    private ReadingPayloadDTO generateFakeReading() {
        Random random = new Random();
        String sampleCode = "SMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Simulando parâmetros biomédicos reais
        double wbc = 4.0 + (random.nextDouble() * 6.0); // Leucócitos
        double rbc = 3.8 + (random.nextDouble() * 2.0); // Hemácias
        int plt = 150 + random.nextInt(250);            // Plaquetas

        String rawData = String.format("WBC: %.2f, RBC: %.2f, PLT: %d", wbc, rbc, plt);

        // Usamos o ID 1, que é o procedimento de Hemograma que já inserimos no seu banco de dados
        return new ReadingPayloadDTO(sampleCode, "Sysmex XN-1000", rawData, 1L);
    }


    @Retryable(value = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 5000))
    public void sendDataToCoreApi(ReadingPayloadDTO payload, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<ReadingPayloadDTO> request = new HttpEntity<>(payload, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                CORE_API_URL + "/readings",
                HttpMethod.POST,
                request,
                String.class
        );

        if (response.getStatusCode() == HttpStatus.CREATED) {
            System.out.println("[SUCESSO] Dados da amostra " + payload.sampleCode() + " enviados para a nuvem às " + LocalDateTime.now());
        }
    }
}