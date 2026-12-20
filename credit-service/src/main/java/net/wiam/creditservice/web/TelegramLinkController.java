package net.wiam.creditservice.web;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import net.wiam.creditservice.dto.TelegramLinkCodeView;
import net.wiam.creditservice.dto.TelegramStatusView;
import net.wiam.creditservice.entities.TelegramLinkCode;
import net.wiam.creditservice.service.TelegramLinkService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/credits/telegram")
@PreAuthorize("hasRole('CLIENT')")
@SecurityRequirement(name = "bearer-jwt")
public class TelegramLinkController {
    private final TelegramLinkService linkService;

    public TelegramLinkController(TelegramLinkService linkService) {
        this.linkService = linkService;
    }

    @PostMapping("/link-code")
    public ResponseEntity<TelegramLinkCodeView> generateCode(@AuthenticationPrincipal Jwt jwt) {
        TelegramLinkCode code = linkService.createCode(
                jwt.getSubject(), jwt.getClaimAsString("preferred_username"), CreditController.displayName(jwt));
        return ResponseEntity.status(HttpStatus.CREATED).body(new TelegramLinkCodeView(
                code.getCode(), code.getExpiresAt().toString(), "/link " + code.getCode()));
    }

    @GetMapping("/status")
    public TelegramStatusView status(@AuthenticationPrincipal Jwt jwt) {
        long count = linkService.countLinks(jwt.getSubject());
        return new TelegramStatusView(count > 0, count);
    }

    @DeleteMapping("/link")
    public ResponseEntity<Void> unlink(@AuthenticationPrincipal Jwt jwt) {
        linkService.unlink(jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
