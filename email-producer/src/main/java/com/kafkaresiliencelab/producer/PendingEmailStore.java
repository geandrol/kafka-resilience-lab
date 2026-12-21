package com.kafkaresiliencelab.producer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.*;

/** Armazenamento EM MEMORIA. Perde tudo ao reiniciar; nao serve para producao. */
@Component
public class PendingEmailStore {
    public record PendingEmail(EmailRequestedEvent event, int attempts, Instant firstFailedAt,
                               Instant lastAttemptAt, String reason) {}
    private final LinkedHashMap<UUID, PendingEmail> queue = new LinkedHashMap<>();
    private final int capacity;
    public PendingEmailStore(@Value("${lab.pending-capacity:1000}") int capacity) { this.capacity=capacity; }

    public synchronized boolean enqueue(EmailRequestedEvent event, String reason) {
        if (queue.containsKey(event.eventId())) return true;
        if (queue.size() >= capacity) return false;
        var now = Instant.now();
        queue.put(event.eventId(), new PendingEmail(event,1,now,now,reason));
        return true;
    }
    public synchronized List<PendingEmail> list() { return List.copyOf(queue.values()); }
    public synchronized void remove(UUID id) { queue.remove(id); }
    public synchronized void failed(UUID id, String reason) {
        var value = queue.get(id);
        if (value != null) queue.put(id,new PendingEmail(value.event(),value.attempts()+1,
                value.firstFailedAt(),Instant.now(),reason));
    }
}
