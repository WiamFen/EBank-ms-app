package net.wiam.notificationservice.service;

import net.wiam.notificationservice.events.CreditEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationMessageTest {

    private CreditEvent event(String status, String reason) {
        return new CreditEvent("evt-1", "CREDIT_DECIDED", "CR-2026-000001", "sub-1", "mohammed",
                new BigDecimal("50000.00"), 60, status, reason, "conseiller", "TELEGRAM", "2026-12-19T10:00:00Z");
    }

    @Test
    void acceptedMessageMentionsReferenceAndReason() {
        String message = NotificationService.buildMessage(event("ACCEPTED", "Dossier complet"));
        assertTrue(message.contains("CR-2026-000001"));
        assertTrue(message.contains("acceptée"));
        assertTrue(message.contains("Dossier complet"));
        assertTrue(message.contains("50000 MAD"));
    }

    @Test
    void rejectedMessage() {
        assertTrue(NotificationService.buildMessage(event("REJECTED", "Revenus insuffisants")).contains("refusée"));
    }
}
