# Arquitetura e decisões

```mermaid
flowchart TD
  A[POST /api/emails] --> B[EmailService]
  B --> C[EmailPublisher: Resilience4j Retry e Circuit Breaker]
  C -->|ACK| K[(Kafka: email.requested.v1)]
  C -->|Falha| F[PendingEmailStore - memória]
  F --> R[PendingRetryService]
  R --> C
  K --> L[EmailListener]
  L --> O[Log no console]
```

**Producer** publica eventos com `KafkaTemplate.send().get(...)`: aguarda ACK com timeout. **Consumer** desserializa JSON e registra o evento, usando deduplicação em memória.

### Garantias reais
- HTTP 202 indica aceitação da solicitação; `PUBLISHED` é confirmação Kafka, `PENDING` é fallback em memória.
- Em perda de ACK, o reenvio pode duplicar a publicação; não há exatamente-uma-vez de ponta a ponta.
- Fallback e idempotência são voláteis, exclusivamente para estudo.
- Circuit Breaker e Retry requerem teste de integração para validar comportamento sob indisponibilidade.

### Próxima evolução
Persistir Outbox em PostgreSQL, habilitar DLT, deduplicação persistente, métricas, logs correlacionados, autenticação de endpoints administrativos e Kafka seguro/replicado.
