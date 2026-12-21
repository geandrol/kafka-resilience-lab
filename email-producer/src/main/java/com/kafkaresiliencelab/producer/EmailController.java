package com.kafkaresiliencelab.producer;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/emails")
public class EmailController {
    private final EmailService service;
    private final PendingEmailStore pending;
    private final PendingRetryService retry;
    public EmailController(EmailService service,PendingEmailStore pending,PendingRetryService retry) {
        this.service=service;this.pending=pending;this.retry=retry;
    }
    @PostMapping
    public ResponseEntity<EmailService.Submission> send(@Valid @RequestBody EmailRequest request) {
        return ResponseEntity.accepted().body(service.submit(request));
    }
    @GetMapping("/pending") public List<PendingEmailStore.PendingEmail> pending() { return pending.list(); }
    @GetMapping("/pending/count") public Map<String,Integer> count() { return Map.of("count",pending.list().size()); }
    @PostMapping("/pending/retry") public Map<String,Integer> retryNow() { return Map.of("processed",retry.retry()); }
}
