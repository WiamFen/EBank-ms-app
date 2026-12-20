package net.wiam.creditservice.dto;

public record DashboardView(
        long pending,
        long accepted,
        long rejected,
        long total,
        long decidedCount,
        Long averageDecisionDelaySeconds) {
}
