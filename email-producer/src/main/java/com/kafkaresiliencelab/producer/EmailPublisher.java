package com.kafkaresiliencelab.producer;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

/** Aguarda ACK do broker; chamar send() sem aguardar nao confirma publicacao. */
@Service
public class EmailPublisher {
    private final KafkaTemplate<String, EmailRequestedEvent> kafka;
    public EmailPublisher(KafkaTemplate<String, EmailRequestedEvent> kafka) { this.kafka=kafka; }

    // Retry externo ao Circuit Breaker: circuit breaker registra cada tentativa.
    // Nesta amostra o fallback e tratado no service para nao esconder o erro.
    @Retry(name="kafkaPublish")
    @CircuitBreaker(name="kafkaPublish")
    public void publish(EmailRequestedEvent event) throws Exception {
        kafka.send("email.requested.v1",event.to(),event).get(12, TimeUnit.SECONDS);
    }
}
