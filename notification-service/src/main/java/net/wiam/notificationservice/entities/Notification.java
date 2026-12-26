package net.wiam.notificationservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Une notification par évènement de décision : la contrainte d'unicité sur eventId garantit l'idempotence. */
@Entity
@Table(name = "notification", uniqueConstraints = @UniqueConstraint(name = "uk_notification_event", columnNames = "eventId"))
@Getter @Setter @NoArgsConstructor
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String eventId;
    /** sub Keycloak du client destinataire. */
    @Column(nullable = false)
    private String customerId;
    private String reference;
    private String status;
    @Column(length = 2000)
    private String message;
    private Instant createdAt;
    private boolean seen;
}
