# Kafka Resilience Lab

Laboratório de Java 21, Spring Boot, Kafka e Resilience4j. São dois microsserviços: **email-producer** (API REST) e **email-consumer** (consome o evento e simula o e-mail no console).

## Executar
Pré-requisitos: Docker com Compose, Java 21 e Maven 3.9+.

1. `docker compose up -d` (Kafka: `localhost:9092`; Kafka UI: http://localhost:8085).
2. Em outro terminal, `cd email-consumer && mvn spring-boot:run`.
3. Em outro terminal, `cd email-producer && mvn spring-boot:run`.
4. Execute o arquivo `requests.http` no VS Code, ou envie um `POST` com JSON para `http://localhost:8080/api/emails`.
5. Veja a saída do Consumer e a interface Kafka UI.

## Experimentos
- `docker compose stop kafka`, publique mensagens: o Producer usa Retry + Circuit Breaker e fila de fallback em memória.
- `GET /api/emails/pending` mostra pendências. Reinicie com `docker compose start kafka` e aguarde o envio agendado.
- Pare o Consumer, envie eventos, reinicie o Consumer para observar os offsets.
- Envie duas vezes o mesmo `eventId` por código (exercício) e examine a deduplicação educacional.

Veja [Cookbook](docs/COOKBOOK.md) e [Plano](docs/STUDY-PLAN.md).

### Limitações deliberadas
**Sem envio real de e-mail.** Fila e deduplicação em memória são perdidas após reinício, não garantem consistência entre réplicas, e publicação assíncrona pode ser duplicada em falhas ambíguas. Para produção use persistência, Outbox, deduplicação persistente e autenticação. Os testes e a execução com broker real precisam ser validados em sua máquina.
