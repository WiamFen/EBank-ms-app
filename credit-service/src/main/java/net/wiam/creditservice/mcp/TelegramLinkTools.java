package net.wiam.creditservice.mcp;

import net.wiam.creditservice.entities.TelegramLink;
import net.wiam.creditservice.service.TelegramLinkService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TelegramLinkTools {
    private final TelegramLinkService linkService;
    private final BotSignatureVerifier verifier;

    public TelegramLinkTools(TelegramLinkService linkService, BotSignatureVerifier verifier) {
        this.linkService = linkService;
        this.verifier = verifier;
    }

    @McpTool(description = "Associe un chat Telegram à l'identité E-Bank d'un client grâce au code généré dans l'application Angular. Réservé au bot (preuve HMAC).")
    public String linkTelegramAccount(
            @McpToolParam(description = "Code d'association affiché dans l'application Angular") String code,
            @McpToolParam(description = "Identifiant du chat Telegram") String telegramChatId,
            @McpToolParam(description = "Horodatage en millisecondes fourni par le bot") String timestamp,
            @McpToolParam(description = "Preuve HMAC fournie par le bot") String proof) {
        String normalized = code == null ? "" : code.trim().toUpperCase();
        if (!verifier.isValid("link", telegramChatId, normalized, timestamp, proof)) {
            return "INVALID_PROOF|Appel non autorisé";
        }
        Optional<TelegramLink> link = linkService.link(normalized, telegramChatId);
        return link.map(l -> "LINKED|" + l.getCustomerUsername())
                .orElse("INVALID_CODE|Code invalide, expiré ou déjà utilisé");
    }

    @McpTool(description = "Indique si un chat Telegram est associé à un compte E-Bank. Réservé au bot (preuve HMAC).")
    public String getTelegramLinkStatus(
            @McpToolParam(description = "Identifiant du chat Telegram") String telegramChatId,
            @McpToolParam(description = "Horodatage en millisecondes fourni par le bot") String timestamp,
            @McpToolParam(description = "Preuve HMAC fournie par le bot") String proof) {
        if (!verifier.isValid("status", telegramChatId, "", timestamp, proof)) {
            return "INVALID_PROOF|Appel non autorisé";
        }
        return linkService.findByChatId(telegramChatId)
                .map(l -> "LINKED|" + l.getCustomerUsername())
                .orElse("NOT_LINKED|Compte Telegram non associé");
    }
}
