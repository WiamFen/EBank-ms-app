package net.wiam.creditservice.repositories;

import net.wiam.creditservice.entities.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, String> {
    List<OutboxEvent> findTop50BySentAtIsNullOrderByCreatedAtAsc();

    Optional<OutboxEvent> findFirstByMessageKeyAndEventTypeOrderByCreatedAtDesc(String messageKey, String eventType);
}
