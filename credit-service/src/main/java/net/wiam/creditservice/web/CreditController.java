package net.wiam.creditservice.web;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import net.wiam.creditservice.dto.CreditCreateRequest;
import net.wiam.creditservice.dto.CreditRequestView;
import net.wiam.creditservice.dto.DashboardView;
import net.wiam.creditservice.dto.DecisionRequest;
import net.wiam.creditservice.entities.CreditChannel;
import net.wiam.creditservice.entities.CreditRequest;
import net.wiam.creditservice.entities.CreditStatus;
import net.wiam.creditservice.service.CreditService;
import net.wiam.creditservice.service.OutboxService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/credits")
@SecurityRequirement(name = "bearer-jwt")
public class CreditController {
    private final CreditService creditService;
    private final OutboxService outboxService;

    public CreditController(CreditService creditService, OutboxService outboxService) {
        this.creditService = creditService;
        this.outboxService = outboxService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<CreditRequestView> create(@Valid @RequestBody CreditCreateRequest body,
                                                    @AuthenticationPrincipal Jwt jwt) {
        CreditRequest created = creditService.create(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                displayName(jwt),
                body.amount(),
                body.durationMonths(),
                CreditChannel.ANGULAR);
        return ResponseEntity.status(HttpStatus.CREATED).body(CreditRequestView.from(created));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CLIENT')")
    public List<CreditRequestView> myRequests(@AuthenticationPrincipal Jwt jwt) {
        return creditService.findByCustomer(jwt.getSubject()).stream().map(CreditRequestView::from).toList();
    }

    @GetMapping
    @PreAuthorize("hasRole('CONSEILLER')")
    public List<CreditRequestView> list(
            @RequestParam(required = false) CreditStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return creditService.search(status, from, to).stream().map(CreditRequestView::from).toList();
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('CONSEILLER')")
    public DashboardView dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return creditService.dashboard(from, to);
    }

    @GetMapping("/{reference}")
    public CreditRequestView getByReference(@PathVariable String reference,
                                            @AuthenticationPrincipal Jwt jwt,
                                            Authentication authentication) {
        CreditRequest r = creditService.getByReference(reference);
        boolean advisor = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CONSEILLER".equals(a.getAuthority()));
        if (!advisor && !r.getCustomerId().equals(jwt.getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette demande ne vous appartient pas");
        }
        return CreditRequestView.from(r);
    }

    @PutMapping("/{reference}/decision")
    @PreAuthorize("hasRole('CONSEILLER')")
    public CreditRequestView decide(@PathVariable String reference,
                                    @Valid @RequestBody DecisionRequest body,
                                    @AuthenticationPrincipal Jwt jwt) {
        String advisor = jwt.getClaimAsString("preferred_username");
        return CreditRequestView.from(creditService.decide(reference, body.decision(), body.reason(), advisor));
    }

    @PostMapping("/{reference}/decision/replay")
    @PreAuthorize("hasRole('CONSEILLER')")
    public Map<String, String> replayDecision(@PathVariable String reference) {
        boolean sent = outboxService.replay(reference, OutboxService.CREDIT_DECIDED);
        if (!sent) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Aucun évènement de décision enregistré pour " + reference);
        }
        return Map.of("message", "Évènement de décision de " + reference + " republié sur Kafka (même identifiant)");
    }

    static String displayName(Jwt jwt) {
        String name = jwt.getClaimAsString("name");
        return name != null && !name.isBlank() ? name : jwt.getClaimAsString("preferred_username");
    }
}
