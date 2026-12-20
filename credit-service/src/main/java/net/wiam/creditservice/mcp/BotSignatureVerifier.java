package net.wiam.creditservice.mcp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BotSignatureVerifier {
    private static final long MAX_SKEW_MILLIS = 5 * 60 * 1000L;

    private final String secret;

    public BotSignatureVerifier(@Value("${ebank.telegram.shared-secret}") String secret) {
        this.secret = secret;
    }

    public boolean isValid(String operation, String chatId, String args, String timestamp, String proof) {
        return HmacSigner.verify(secret, operation, chatId, args, timestamp, proof,
                System.currentTimeMillis(), MAX_SKEW_MILLIS);
    }
}
