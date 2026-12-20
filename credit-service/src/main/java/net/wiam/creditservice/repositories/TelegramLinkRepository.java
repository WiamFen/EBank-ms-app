package net.wiam.creditservice.repositories;

import net.wiam.creditservice.entities.TelegramLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramLinkRepository extends JpaRepository<TelegramLink, Long> {
    Optional<TelegramLink> findByTelegramChatId(String telegramChatId);

    long countByCustomerId(String customerId);

    void deleteByCustomerId(String customerId);
}
