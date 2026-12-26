package net.wiam.notificationservice.web;

import net.wiam.notificationservice.events.DecisionEventListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Pilotage du consommateur pour la démonstration (arrêt avant une décision, redémarrage ensuite).
 * Arrêter le processus du service produit le même effet.
 */
@RestController
@RequestMapping("/notifications/admin/consumer")
@PreAuthorize("hasRole('CONSEILLER')")
public class ConsumerAdminController {
    private final KafkaListenerEndpointRegistry registry;

    public ConsumerAdminController(KafkaListenerEndpointRegistry registry) {
        this.registry = registry;
    }

    @GetMapping
    public Map<String, Object> status() {
        return Map.of("running", container().isRunning());
    }

    @PostMapping("/stop")
    public Map<String, Object> stop() {
        container().stop();
        return Map.of("running", container().isRunning());
    }

    @PostMapping("/start")
    public Map<String, Object> start() {
        MessageListenerContainer c = container();
        if (!c.isRunning()) {
            c.start();
        }
        return Map.of("running", c.isRunning());
    }

    private MessageListenerContainer container() {
        return registry.getListenerContainer(DecisionEventListener.LISTENER_ID);
    }
}
