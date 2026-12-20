package net.wiam.creditservice.service;

import net.wiam.creditservice.entities.TelegramLink;
import net.wiam.creditservice.entities.TelegramLinkCode;
import net.wiam.creditservice.repositories.TelegramLinkCodeRepository;
import net.wiam.creditservice.repositories.TelegramLinkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class TelegramLinkService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 8;
    private static final long CODE_VALIDITY_MINUTES = 10;

    private final TelegramLinkRepository linkRepository;
    private final TelegramLinkCodeRepository codeRepository;

    public TelegramLinkService(TelegramLinkRepository linkRepository, TelegramLinkCodeRepository codeRepository) {
        this.linkRepository = linkRepository;
        this.codeRepository = codeRepository;
    }

    @Transactional
    public TelegramLinkCode createCode(String customerId, String username, String fullName) {
        codeRepository.deleteByCustomerId(customerId); // un seul code actif par client
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        TelegramLinkCode code = new TelegramLinkCode();
        code.setCode(sb.toString());
        code.setCustomerId(customerId);
        code.setCustomerUsername(username);
        code.setCustomerFullName(fullName);
        code.setExpiresAt(Instant.now().plus(CODE_VALIDITY_MINUTES, ChronoUnit.MINUTES));
        code.setUsed(false);
        return codeRepository.save(code);
    }

    @Transactional
    public Optional<TelegramLink> link(String rawCode, String telegramChatId) {
        if (rawCode == null || telegramChatId == null) {
            return Optional.empty();
        }
        String normalized = rawCode.trim().toUpperCase();
        TelegramLinkCode code = codeRepository.findById(normalized).orElse(null);
        if (code == null || code.isUsed() || code.getExpiresAt().isBefore(Instant.now())) {
            return Optional.empty();
        }
        TelegramLink link = linkRepository.findByTelegramChatId(telegramChatId).orElseGet(TelegramLink::new);
        link.setTelegramChatId(telegramChatId);
        link.setCustomerId(code.getCustomerId());
        link.setCustomerUsername(code.getCustomerUsername());
        link.setCustomerFullName(code.getCustomerFullName());
        link.setLinkedAt(Instant.now());
        link = linkRepository.save(link);
        code.setUsed(true);
        codeRepository.save(code);
        return Optional.of(link);
    }

    @Transactional(readOnly = true)
    public Optional<TelegramLink> findByChatId(String telegramChatId) {
        return linkRepository.findByTelegramChatId(telegramChatId);
    }

    @Transactional(readOnly = true)
    public long countLinks(String customerId) {
        return linkRepository.countByCustomerId(customerId);
    }

    @Transactional
    public void unlink(String customerId) {
        linkRepository.deleteByCustomerId(customerId);
        codeRepository.deleteByCustomerId(customerId);
    }
}
