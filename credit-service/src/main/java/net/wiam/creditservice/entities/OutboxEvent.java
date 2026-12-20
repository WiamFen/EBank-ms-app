package net.wiam.creditservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "outbox_event")
@Getter @Setter @NoArgsConstructor
public class OutboxEvent {
    @Id
    private String eventId;
    @Column(nullable = false)
    private String topic;
    @Column(nullable = false)
    private String messageKey;
    @Column(nullable = false)
    private String eventType;
    @Column(nullable = false, length = 4000)
    private String payload;
    @Column(nullable = false)
    private Instant createdAt;
    private Instant sentAt;
}
