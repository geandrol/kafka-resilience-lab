package com.kafkaresiliencelab.producer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PendingEmailStoreTest {
    @Test void neverAddsSameEventTwice() {
        var store = new PendingEmailStore(1);
        var event = EmailRequestedEvent.from(new EmailRequest("a@exemplo.com", "Assunto", "Corpo"));
        assertTrue(store.enqueue(event, "broker offline"));
        assertTrue(store.enqueue(event, "broker offline"));
        assertEquals(1,store.list().size());
        var another = EmailRequestedEvent.from(new EmailRequest("b@exemplo.com", "Assunto", "Corpo"));
        assertFalse(store.enqueue(another, "broker offline"));
    }
}
