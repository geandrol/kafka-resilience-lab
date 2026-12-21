package com.kafkaresiliencelab.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EmailListener {
    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);
    // Idempotencia ilustrativa: nao persiste ao reiniciar e nao e distribuida.
    private final Set<UUID> consumed = ConcurrentHashMap.newKeySet();

    @KafkaListener(topics="email.requested.v1",groupId="email-service-group")
    public void onEmail(ConsumerRecord<String,EmailRequestedEvent> record) {
        var event=record.value();
        if (!consumed.add(event.eventId())) {
            log.info("Evento duplicado ignorado: {}",event.eventId());
            return;
        }
        log.info("[EMAIL RECEBIDO] eventId={} to={} subject={} partition={} offset={}",
                event.eventId(),event.to(),event.subject(),record.partition(),record.offset());
        log.info("[SIMULACAO] Corpo: {}",event.body());
    }
}
