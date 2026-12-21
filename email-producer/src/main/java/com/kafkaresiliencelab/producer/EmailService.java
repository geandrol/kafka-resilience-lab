package com.kafkaresiliencelab.producer;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmailService {
    private final EmailPublisher publisher;
    private final PendingEmailStore pending;
    public EmailService(EmailPublisher publisher, PendingEmailStore pending) {
        this.publisher=publisher;this.pending=pending;
    }
    public Submission submit(EmailRequest request) {
        EmailRequestedEvent event = EmailRequestedEvent.from(request);
        try {
            publisher.publish(event);
            return new Submission(event.eventId().toString(),"PUBLISHED");
        } catch (Exception e) {
            // Fallback apos esgotar retries ou circuito aberto.
            if (!pending.enqueue(event,e.getClass().getSimpleName()+": "+e.getMessage())) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Fila de fallback cheia");
            }
            return new Submission(event.eventId().toString(),"PENDING");
        }
    }
    public record Submission(String eventId,String status) {}
}
