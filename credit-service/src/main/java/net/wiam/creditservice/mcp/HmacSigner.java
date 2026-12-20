package net.wiam.creditservice.mcp;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;

public final class HmacSigner {
    private HmacSigner() {
    }

    public static String sign(String secret, String operation, String chatId, String args, String timestamp) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(
                    (operation + "|" + chatId + "|" + args + "|" + timestamp).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : raw) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC indisponible", e);
        }
    }

    public static boolean verify(String secret, String operation, String chatId, String args,
                                 String timestamp, String proof, long nowMillis, long maxSkewMillis) {
        if (proof == null || timestamp == null || chatId == null) {
            return false;
        }
        long ts;
        try {
            ts = Long.parseLong(timestamp.trim());
        } catch (NumberFormatException e) {
            return false;
        }
        if (Math.abs(nowMillis - ts) > maxSkewMillis) {
            return false;
        }
        String expected = sign(secret, operation, chatId, args, timestamp.trim());
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), proof.trim().getBytes(StandardCharsets.UTF_8));
    }
}
