package uz.teznasiya.ledger.dto;

import uz.teznasiya.ledger.model.LedgerEntryType;
import uz.teznasiya.ledger.model.LedgerTransaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LedgerTransactionResponse(
        UUID id,
        UUID contractId,
        UUID scheduleId,
        BigDecimal amount,
        LedgerEntryType type,
        String idempotencyKey,
        Instant createdAt
) {

    public static LedgerTransactionResponse from(LedgerTransaction tx) {
        return new LedgerTransactionResponse(
                tx.getId(),
                tx.getInstallmentContract() != null ? tx.getInstallmentContract().getId() : null,
                tx.getRepaymentSchedule() != null ? tx.getRepaymentSchedule().getId() : null,
                tx.getAmount(),
                tx.getLedgerEntryType(),
                tx.getIdempotencyKey(),
                tx.getCreatedAt()
        );
    }

}
