# Synergy - Integration Simulator (Serviço Cliente)

Este microsserviço faz parte do ecossistema do projeto **Synergy (Global Solution FIAP - ODS 9)**. Ele atua como um simulador de conectividade para infraestruturas de saúde, representando equipamentos laboratoriais (como analisadores hematológicos e espectrômetros). 

Sua função principal é gerar leituras médicas em tempo real, autenticar-se na API Core via JWT e disparar os dados utilizando estratégias de resiliência e tratamento de falhas.

## 👥 Integrantes do Grupo
* **Enzo Rodrigues** - RM: [553377]
* **Rafael Cristofali** - RM: [553521]
* **Gabriel Mediotti** - RM: [552632]
* **Hugo Santos** - RM: [553266]
* **Maria Julia** - RM: [553384]

## 🚀 Tecnologias Utilizadas
* **Java**
* **Spring Boot 3**
* **Spring Web (RestTemplate)** (Comunicação HTTP Cliente)
* **Spring Retry & AOP** (Estratégia de Resiliência/Fallback)
* **Spring Scheduling** (Automação e Tarefas Agendadas)
* **Spring Boot Actuator** (Observabilidade)

## 🧠 Arquitetura de Comunicação e Resiliência
Para cumprir o requisito de **Comunicação Entre Serviços**, esta aplicação envia cargas de dados (Payloads DTO) para a API Principal (na porta `8080`) de forma assíncrona/agendada a cada 30 segundos.

**Tratamento de Falhas (Retry):**
Caso a API Core principal fique fora do ar (Connection Refused), este serviço utiliza a anotação `@Retryable`. Ele tentará reenviar a carga de dados até 3 vezes, aguardando um *backoff* (atraso) de 5 segundos entre as tentativas antes de acusar falha, garantindo tolerância a falhas na infraestrutura de comunicação.

## ⚙️ Como Executar o Projeto

1. **Pré-requisito Crítico:** A **API Core (Synergy)** precisa estar compilada, com os dados básicos de paciente/guia/procedimento populados no banco PostgreSQL e rodando na porta `8080`.
2. **Rodando a Integração:** Execute a classe principal `SynergyIntegrationApplication.java` na sua IDE. A aplicação subirá na porta `8081`.
3. **Acompanhamento:** Abra o terminal/console da sua IDE. O robô começará a autenticar e disparar amostras simuladas automaticamente a cada 30 segundos, gerando logs estruturados de SUCESSO ou FALHA.

## 🩺 Observabilidade (Health Check)
Acesse a saúde da aplicação através do Spring Boot Actuator:
👉 **[http://localhost:8081/actuator/health](http://localhost:8081/actuator/health)**
