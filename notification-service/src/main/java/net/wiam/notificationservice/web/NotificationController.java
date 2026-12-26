package net.wiam.notificationservice.web;

import net.wiam.notificationservice.entities.Notification;
import net.wiam.notificationservice.repositories.NotificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Chaque client ne consulte que ses propres notifications (filtre sur le sub du jeton). */
@RestController
@RequestMapping("/notifications")
@PreAuthorize("hasRole('CLIENT')")
public class NotificationController {
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/my")
    public List<Notification> myNotifications(@AuthenticationPrincipal Jwt jwt) {
        return repository.findByCustomerIdOrderByCreatedAtDesc(jwt.getSubject());
    }

    @GetMapping("/my/unread-count")
    public Map<String, Long> unreadCount(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("unread", repository.countByCustomerIdAndSeenFalse(jwt.getSubject()));
    }

    @PutMapping("/{id}/read")
    public Notification markAsRead(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification introuvable"));
        if (!n.getCustomerId().equals(jwt.getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette notification ne vous appartient pas");
        }
        n.setSeen(true);
        return repository.save(n);
    }
}
