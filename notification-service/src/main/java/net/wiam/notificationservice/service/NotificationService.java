package net.wiam.notificationservice.service;

import net.wiam.notificationservice.entities.Notification;
import net.wiam.notificationservice.events.CreditEvent;
import net.wiam.notificationservice.repositories.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    /**
     * Crée la notification d'une décision. Idempotent : un évènement reçu plusieurs fois (rejeu, livraison
     * at-least-once) ne produit qu'une seule notification (vérification + contrainte unique sur eventId).
     * @return true si une notification a été créée, false s'il s'agissait d'un doublon
     */
    public boolean handleDecision(CreditEvent event) {
        if (event == null || event.eventId() == null || event.customerId() == null) {
            log.warn("Évènement ignoré (incomplet) : {}", event);
            return false;
        }
        if (repository.existsByEventId(event.eventId())) {
            log.info("Doublon ignoré : eventId={} reference={}", event.eventId(), event.reference());
            return false;
        }
        Notification n = new Notification();
        n.setEventId(event.eventId());
        n.setCustomerId(event.customerId());
        n.setReference(event.reference());
        n.setStatus(event.status());
        n.setMessage(buildMessage(event));
        n.setCreatedAt(Instant.now());
        n.setSeen(false);
        try {
            repository.saveAndFlush(n);
            log.info("Notification créée : reference={} status={} eventId={}", event.reference(), event.status(), event.eventId());
            return true;
        } catch (DataIntegrityViolationException duplicate) {
            // Deux consommateurs concurrents : la contrainte unique protège contre le doublon.
            log.info("Doublon détecté par la contrainte unique : eventId={}", event.eventId());
            return false;
        }
    }

    static String buildMessage(CreditEvent e) {
        String verdict = "ACCEPTED".equals(e.status()) ? "acceptée" : "refusée";
        String amount = e.amount() == null ? "" : e.amount().stripTrailingZeros().toPlainString();
        String reason = e.decisionReason() == null || e.decisionReason().isBlank() ? "" : " Motif : " + e.decisionReason();
        return "Votre demande de crédit " + e.reference() + " (" + amount + " MAD sur " + e.durationMonths()
                + " mois) a été " + verdict + "." + reason;
    }
}
