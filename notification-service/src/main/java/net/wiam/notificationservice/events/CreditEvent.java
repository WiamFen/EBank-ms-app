package net.wiam.notificationservice.events;

import java.math.BigDecimal;

/** Copie côté consommateur du contrat de l'évènement publié par credit-service. */
public record CreditEvent(
        String eventId,
        String eventType,
        String reference,
        String customerId,
        String customerUsername,
        BigDecimal amount,
        int durationMonths,
        String status,
        String decisionReason,
        String decidedBy,
        String channel,
        String occurredAt) {
}
