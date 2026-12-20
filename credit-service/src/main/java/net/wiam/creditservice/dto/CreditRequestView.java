package net.wiam.creditservice.dto;

import net.wiam.creditservice.entities.CreditRequest;

import java.math.BigDecimal;

public record CreditRequestView(
        String reference,
        String customerUsername,
        String customerFullName,
        BigDecimal amount,
        int durationMonths,
        String status,
        String channel,
        String createdAt,
        String decidedAt,
        String decisionReason,
        String decidedBy) {

    public static CreditRequestView from(CreditRequest r) {
        return new CreditRequestView(
                r.getReference(),
                r.getCustomerUsername(),
                r.getCustomerFullName(),
                r.getAmount(),
                r.getDurationMonths(),
                r.getStatus().name(),
                r.getChannel().name(),
                r.getCreatedAt().toString(),
                r.getDecidedAt() == null ? null : r.getDecidedAt().toString(),
                r.getDecisionReason(),
                r.getDecidedBy());
    }
}
