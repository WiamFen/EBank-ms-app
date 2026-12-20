package net.wiam.creditservice.service;

import net.wiam.creditservice.dto.DashboardView;
import net.wiam.creditservice.dto.DecisionType;
import net.wiam.creditservice.entities.CreditChannel;
import net.wiam.creditservice.entities.CreditRequest;
import net.wiam.creditservice.entities.CreditStatus;
import net.wiam.creditservice.repositories.CreditRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.util.List;

@Service
public class CreditService {
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("1000");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("2000000");
    public static final int MIN_MONTHS = 6;
    public static final int MAX_MONTHS = 360;

    private static final Instant FAR_PAST = Instant.EPOCH;
    private static final Instant FAR_FUTURE = Instant.parse("2200-01-01T00:00:00Z");

    private final CreditRequestRepository repository;
    private final OutboxService outboxService;

    public CreditService(CreditRequestRepository repository, OutboxService outboxService) {
        this.repository = repository;
        this.outboxService = outboxService;
    }

    public static void validate(BigDecimal amount, Integer months) {
        if (amount == null || amount.compareTo(MIN_AMOUNT) < 0 || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("Le montant doit être compris entre 1000 et 2000000 MAD");
        }
        if (months == null || months < MIN_MONTHS || months > MAX_MONTHS) {
            throw new IllegalArgumentException("La durée doit être comprise entre 6 et 360 mois");
        }
    }

    @Transactional
    public CreditRequest create(String customerId, String username, String fullName,
                                BigDecimal amount, int durationMonths, CreditChannel channel) {
        validate(amount, durationMonths);
        CreditRequest r = new CreditRequest();
        r.setCustomerId(customerId);
        r.setCustomerUsername(username);
        r.setCustomerFullName(fullName);
        r.setAmount(amount);
        r.setDurationMonths(durationMonths);
        r.setStatus(CreditStatus.PENDING);
        r.setChannel(channel);
        r.setCreatedAt(Instant.now());
        r = repository.saveAndFlush(r);
        r.setReference(String.format("CR-%d-%06d", Year.now().getValue(), r.getId()));
        r = repository.save(r);
        outboxService.record(OutboxService.CREDIT_CREATED, r);
        return r;
    }

    @Transactional(readOnly = true)
    public CreditRequest getByReference(String reference) {
        return repository.findByReference(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable : " + reference));
    }

    @Transactional(readOnly = true)
    public List<CreditRequest> findByCustomer(String customerId) {
        return repository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    @Transactional(readOnly = true)
    public List<CreditRequest> search(CreditStatus status, LocalDate from, LocalDate to) {
        return repository
                .findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(start(from), endExclusive(to))
                .stream()
                .filter(r -> status == null || r.getStatus() == status)
                .toList();
    }

    @Transactional
    public CreditRequest decide(String reference, DecisionType decision, String reason, String advisor) {
        CreditRequest r = getByReference(reference);
        if (r.getStatus() != CreditStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La demande " + reference + " a déjà été traitée : sa décision est conservée");
        }
        r.setStatus(decision == DecisionType.ACCEPTED ? CreditStatus.ACCEPTED : CreditStatus.REJECTED);
        r.setDecisionReason(reason.trim());
        r.setDecidedBy(advisor);
        r.setDecidedAt(Instant.now());
        r = repository.save(r);
        outboxService.record(OutboxService.CREDIT_DECIDED, r);
        return r;
    }

    @Transactional(readOnly = true)
    public DashboardView dashboard(LocalDate from, LocalDate to) {
        List<CreditRequest> all = repository
                .findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(start(from), endExclusive(to));
        long pending = all.stream().filter(r -> r.getStatus() == CreditStatus.PENDING).count();
        long accepted = all.stream().filter(r -> r.getStatus() == CreditStatus.ACCEPTED).count();
        long rejected = all.stream().filter(r -> r.getStatus() == CreditStatus.REJECTED).count();
        List<CreditRequest> decided = all.stream().filter(r -> r.getDecidedAt() != null).toList();
        Long average = null;
        if (!decided.isEmpty()) {
            long totalSeconds = decided.stream()
                    .mapToLong(r -> Duration.between(r.getCreatedAt(), r.getDecidedAt()).getSeconds())
                    .sum();
            average = Math.round((double) totalSeconds / decided.size());
        }
        return new DashboardView(pending, accepted, rejected, all.size(), decided.size(), average);
    }

    private static Instant start(LocalDate from) {
        return from == null ? FAR_PAST : from.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }

    private static Instant endExclusive(LocalDate to) {
        return to == null ? FAR_FUTURE : to.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
    }
}
