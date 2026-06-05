package com.fiap.ods9.synergy_integration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Habilita a execução de tarefas automáticas
@EnableRetry      // Habilita a estratégia de falha/tentativa
public class SynergyIntegrationApplication {

	public static void main(String[] args) {
		SpringApplication.run(SynergyIntegrationApplication.class, args);
	}

}
