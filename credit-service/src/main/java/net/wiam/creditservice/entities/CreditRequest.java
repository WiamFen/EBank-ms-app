package net.wiam.creditservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_request")
@Getter @Setter @NoArgsConstructor
public class CreditRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String reference;

    @Column(nullable = false)
    private String customerId;
    private String customerUsername;
    private String customerFullName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private int durationMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CreditStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CreditChannel channel;

    @Column(nullable = false)
    private Instant createdAt;
    private Instant decidedAt;
    @Column(length = 1000)
    private String decisionReason;
    private String decidedBy;

    @Version
    private Long version;
}
