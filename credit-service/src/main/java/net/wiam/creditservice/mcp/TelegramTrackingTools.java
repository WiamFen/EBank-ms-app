package net.wiam.creditservice.mcp;

import net.wiam.creditservice.entities.CreditRequest;
import net.wiam.creditservice.entities.CreditStatus;
import net.wiam.creditservice.entities.TelegramLink;
import net.wiam.creditservice.service.CreditService;
import net.wiam.creditservice.service.TelegramLinkService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TelegramTrackingTools {
    private static final int MAX_ITEMS = 10;

    private final CreditService creditService;
    private final TelegramLinkService linkService;
    private final BotSignatureVerifier verifier;

    public TelegramTrackingTools(CreditService creditService, TelegramLinkService linkService, BotSignatureVerifier verifier) {
        this.creditService = creditService;
        this.linkService = linkService;
        this.verifier = verifier;
    }

    @McpTool(description = "Liste le statut des dernières demandes de crédit du client associé au chat Telegram. Réservé au bot (preuve HMAC).")
    public String listMyCreditRequestsFromTelegram(
            @McpToolParam(description = "Identifiant du chat Telegram") String telegramChatId,
            @McpToolParam(description = "Horodatage en millisecondes fourni par le bot") String timestamp,
            @McpToolParam(description = "Preuve HMAC fournie par le bot") String proof) {
        if (!verifier.isValid("list", telegramChatId, "", timestamp, proof)) {
            return "INVALID_PROOF|Appel non autorisé";
        }
        Optional<TelegramLink> link = linkService.findByChatId(telegramChatId);
        if (link.isEmpty()) {
            return "NOT_LINKED|Compte Telegram non associé à un client E-Bank";
        }
        List<CreditRequest> requests = creditService.findByCustomer(link.get().getCustomerId());
        String lines = requests.stream().limit(MAX_ITEMS).map(TelegramTrackingTools::describe)
                .collect(Collectors.joining(";;"));
        return "LIST|" + lines;
    }

    private static String describe(CreditRequest r) {
        String base = r.getReference() + " - " + r.getAmount().stripTrailingZeros().toPlainString() + " MAD - "
                + r.getDurationMonths() + " mois - " + label(r.getStatus());
        if (r.getDecisionReason() != null && !r.getDecisionReason().isBlank()) {
            base += " (motif : " + sanitize(r.getDecisionReason()) + ")";
        }
        return base;
    }

    private static String label(CreditStatus status) {
        return switch (status) {
            case PENDING -> "En attente";
            case ACCEPTED -> "Acceptée";
            case REJECTED -> "Refusée";
        };
    }

    /** Retire les caractères qui casseraient le format « STATUT|a;;b » ou l'échappement JSON. */
    static String sanitize(String text) {
        return text.replace("|", " ").replace(";;", " ").replace("\"", "'").replace("\\", " ")
                .replaceAll("[\\r\\n\\t]+", " ").trim();
    }
}
