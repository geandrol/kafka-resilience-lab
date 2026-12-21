package com.kafkaresiliencelab.consumer;

import java.time.Instant;
import java.util.UUID;

// Mesmo contrato do Producer; no proximo modulo, extrair para schema versionado.
public record EmailRequestedEvent(UUID eventId, String eventType, int eventVersion,
                                  UUID correlationId, String to, String subject,
                                  String body, Instant createdAt) {}
