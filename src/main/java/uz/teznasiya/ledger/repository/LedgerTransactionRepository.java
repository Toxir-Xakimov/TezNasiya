package uz.teznasiya.ledger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.teznasiya.ledger.model.LedgerTransaction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, UUID> {

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<LedgerTransaction> findByIdempotencyKey(String idempotencyKey);


    List<LedgerTransaction> findAllByOrderByCreatedAtDesc();

    List<LedgerTransaction> findByInstallmentContract_IdOrderByCreatedAtDesc(UUID contractId);

}
