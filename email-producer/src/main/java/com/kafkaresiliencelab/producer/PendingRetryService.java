package com.kafkaresiliencelab.producer;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class PendingRetryService {
    private final PendingEmailStore store;
    private final EmailPublisher publisher;
    private final AtomicBoolean running = new AtomicBoolean();
    public PendingRetryService(PendingEmailStore store,EmailPublisher publisher) {
        this.store=store;this.publisher=publisher;
    }
    @Scheduled(fixedDelayString="${lab.retry-pending-ms:10000}")
    public void scheduledRetry() { retry(); }
    public int retry() {
        if (!running.compareAndSet(false,true)) return 0;
        int processed=0;
        try {
            for (var item:store.list().stream().limit(20).toList()) {
                try {
                    publisher.publish(item.event());
                    store.remove(item.event().eventId()); // Remove somente apos ACK do Kafka.
                    processed++;
                } catch(Exception e) {
                    store.failed(item.event().eventId(), e.toString());
                }
            }
        } finally { running.set(false); }
        return processed;
    }
}
