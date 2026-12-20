package net.wiam.creditservice.mcp;

import net.wiam.creditservice.entities.CreditChannel;
import net.wiam.creditservice.entities.CreditRequest;
import net.wiam.creditservice.entities.TelegramLink;
import net.wiam.creditservice.service.CreditService;
import net.wiam.creditservice.service.TelegramLinkService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class TelegramCreditTools {
    private final CreditService creditService;
    private final TelegramLinkService linkService;
    private final BotSignatureVerifier verifier;

    public TelegramCreditTools(CreditService creditService, TelegramLinkService linkService, BotSignatureVerifier verifier) {
        this.creditService = creditService;
        this.linkService = linkService;
        this.verifier = verifier;
    }

    @McpTool(description = "Transmet au microservice de crédit une demande de crédit confirmée par le client sur Telegram. Réservé au bot (preuve HMAC) : ne jamais l'appeler sans confirmation explicite du client.")
    public String submitCreditRequestFromTelegram(
            @McpToolParam(description = "Identifiant du chat Telegram") String telegramChatId,
            @McpToolParam(description = "Montant du crédit en MAD") String amount,
            @McpToolParam(description = "Durée du crédit en mois") int durationMonths,
            @McpToolParam(description = "Horodatage en millisecondes fourni par le bot") String timestamp,
            @McpToolParam(description = "Preuve HMAC fournie par le bot après confirmation du client") String proof) {
        String args = amount + "|" + durationMonths;
        if (!verifier.isValid("submit", telegramChatId, args, timestamp, proof)) {
            return "INVALID_PROOF|Appel non autorisé";
        }
        Optional<TelegramLink> link = linkService.findByChatId(telegramChatId);
        if (link.isEmpty()) {
            return "NOT_LINKED|Compte Telegram non associé à un client E-Bank";
        }
        try {
            BigDecimal value = new BigDecimal(amount.trim());
            TelegramLink l = link.get();
            CreditRequest created = creditService.create(
                    l.getCustomerId(), l.getCustomerUsername(), l.getCustomerFullName(),
                    value, durationMonths, CreditChannel.TELEGRAM);
            return "SUBMITTED|" + created.getReference();
        } catch (IllegalArgumentException e) {
            return "INVALID_INPUT|" + e.getMessage();
        }
    }
}
