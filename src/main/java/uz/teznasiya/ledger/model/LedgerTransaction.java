package uz.teznasiya.ledger.model;

import jakarta.persistence.*;
import uz.teznasiya.contract.model.InstallmentContract;
import uz.teznasiya.contract.model.RepaymentSchedule;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity(name = "ledger_transactions")
public class LedgerTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private InstallmentContract installmentContract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private RepaymentSchedule repaymentSchedule;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false, length = 30)
    private LedgerEntryType ledgerEntryType;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public LedgerTransaction() {}


    @PrePersist
    public void onCreate() {
        if ( this.createdAt == null ) {
            this.createdAt = Instant.now();
        }
    }


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public InstallmentContract getInstallmentContract() {
        return installmentContract;
    }

    public void setInstallmentContract(InstallmentContract installmentContract) {
        this.installmentContract = installmentContract;
    }

    public RepaymentSchedule getRepaymentSchedule() {
        return repaymentSchedule;
    }

    public void setRepaymentSchedule(RepaymentSchedule repaymentSchedule) {
        this.repaymentSchedule = repaymentSchedule;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LedgerEntryType getLedgerEntryType() {
        return ledgerEntryType;
    }

    public void setLedgerEntryType(LedgerEntryType ledgerEntryType) {
        this.ledgerEntryType = ledgerEntryType;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
