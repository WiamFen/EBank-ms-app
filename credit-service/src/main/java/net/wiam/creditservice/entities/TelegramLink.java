package net.wiam.creditservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "telegram_link")
@Getter @Setter @NoArgsConstructor
public class TelegramLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String telegramChatId;
    @Column(nullable = false)
    private String customerId;
    private String customerUsername;
    private String customerFullName;
    private Instant linkedAt;
}
