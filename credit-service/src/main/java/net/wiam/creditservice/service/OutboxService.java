package net.wiam.creditservice.service;

import net.wiam.creditservice.entities.CreditRequest;
import net.wiam.creditservice.entities.OutboxEvent;
import net.wiam.creditservice.events.CreditEvent;
import net.wiam.creditservice.events.Topics;
import net.wiam.creditservice.repositories.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class OutboxService {
    private static final Logger log = LoggerFactory.getLogger(OutboxService.class);
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    public static final String CREDIT_CREATED = "CREDIT_CREATED";
    public static final String CREDIT_DECIDED = "CREDIT_DECIDED";

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxService(OutboxEventRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public CreditEvent record(String eventType, CreditRequest r) {
        CreditEvent event = new CreditEvent(
                UUID.randomUUID().toString(),
                eventType,
                r.getReference(),
                r.getCustomerId(),
                r.getCustomerUsername(),
                r.getAmount(),
                r.getDurationMonths(),
                r.getStatus().name(),
                r.getDecisionReason(),
                r.getDecidedBy(),
                r.getChannel().name(),
                Instant.now().toString());

        OutboxEvent row = new OutboxEvent();
        row.setEventId(event.eventId());
        row.setEventType(eventType);
        row.setTopic(CREDIT_CREATED.equals(eventType) ? Topics.CREDIT_CREATED : Topics.CREDIT_DECIDED);
        row.setMessageKey(r.getReference());
        row.setPayload(toJson(event));
        row.setCreatedAt(Instant.now());
        outboxRepository.save(row);
        return event;
    }

    @Scheduled(fixedDelayString = "${ebank.outbox.poll-ms:1000}")
    public void publishPending() {
        List<OutboxEvent> pending = outboxRepository.findTop50BySentAtIsNullOrderByCreatedAtAsc();
        for (OutboxEvent e : pending) {
            try {
                kafkaTemplate.send(e.getTopic(), e.getMessageKey(), e.getPayload()).get(10, TimeUnit.SECONDS);
                e.setSentAt(Instant.now());
                outboxRepository.save(e);
                log.info("Kafka <- {} key={} eventId={}", e.getTopic(), e.getMessageKey(), e.getEventId());
            } catch (Exception ex) {
                log.warn("Kafka indisponible, l'évènement {} sera republié : {}", e.getEventId(), ex.getMessage());
                return; // on conserve l'ordre : on réessaiera au prochain passage
            }
        }
    }

    public boolean replay(String reference, String eventType) {
        Optional<OutboxEvent> stored =
                outboxRepository.findFirstByMessageKeyAndEventTypeOrderByCreatedAtDesc(reference, eventType);
        if (stored.isEmpty()) {
            return false;
        }
        OutboxEvent e = stored.get();
        try {
            kafkaTemplate.send(e.getTopic(), e.getMessageKey(), e.getPayload()).get(10, TimeUnit.SECONDS);
            log.info("Kafka <- REJEU {} key={} eventId={}", e.getTopic(), e.getMessageKey(), e.getEventId());
            return true;
        } catch (Exception ex) {
            throw new BrokerUnavailableException("Kafka indisponible : " + ex.getMessage(), ex);
        }
    }

    private static String toJson(CreditEvent event) {
        try {
            return MAPPER.writeValueAsString(event);
        } catch (Exception e) {
            throw new IllegalStateException("Sérialisation de l'évènement impossible", e);
        }
    }
}
