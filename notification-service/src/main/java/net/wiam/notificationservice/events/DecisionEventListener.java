package net.wiam.notificationservice.events;

import net.wiam.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Consomme les évènements de décision (topic credit.decided) et enregistre une notification par évènement. */
@Component
public class DecisionEventListener {
    public static final String LISTENER_ID = "decision-listener";
    private static final Logger log = LoggerFactory.getLogger(DecisionEventListener.class);
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final NotificationService notificationService;

    public DecisionEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(id = LISTENER_ID, topics = "credit.decided", groupId = "notification-service")
    public void onDecision(String payload) {
        CreditEvent event;
        try {
            event = MAPPER.readValue(payload, CreditEvent.class);
        } catch (Exception e) {
            log.error("Message illisible ignoré : {}", payload, e);
            return;
        }
        notificationService.handleDecision(event);
    }
}
