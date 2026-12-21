package com.kafkaresiliencelab.producer;

import java.time.Instant;
import java.util.UUID;

// Contrato JSON compartilhado semanticamente com o Consumer.
public record EmailRequestedEvent(UUID eventId, String eventType, int eventVersion,
                                  UUID correlationId, String to, String subject,
                                  String body, Instant createdAt) {
    public static EmailRequestedEvent from(EmailRequest request) {
        return new EmailRequestedEvent(UUID.randomUUID(), "EMAIL_REQUESTED", 1,
                UUID.randomUUID(), request.to(), request.subject(), request.body(), Instant.now());
    }
}
