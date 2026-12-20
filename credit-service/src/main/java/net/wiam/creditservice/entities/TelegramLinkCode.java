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
@Table(name = "telegram_link_code")
@Getter @Setter @NoArgsConstructor
public class TelegramLinkCode {
    @Id
    private String code;
    @Column(nullable = false)
    private String customerId;
    private String customerUsername;
    private String customerFullName;
    @Column(nullable = false)
    private Instant expiresAt;
    private boolean used;
}
