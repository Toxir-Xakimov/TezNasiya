package uz.teznasiya.contract.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.teznasiya.contract.model.ContractStatus;
import uz.teznasiya.contract.model.InstallmentContract;
import uz.teznasiya.contract.model.RepaymentSchedule;
import uz.teznasiya.contract.model.ScheduleStatus;
import uz.teznasiya.contract.repository.InstallmentContractRepository;
import uz.teznasiya.contract.repository.RepaymentScheduleRepository;
import uz.teznasiya.ledger.model.LedgerEntryType;
import uz.teznasiya.ledger.model.LedgerTransaction;
import uz.teznasiya.ledger.repository.LedgerTransactionRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OverduePenaltyService {

    private static final BigDecimal DAILY_PENALTY_RATE = new BigDecimal("0.005");
    private final RepaymentScheduleRepository repaymentScheduleRepository;
    private final InstallmentContractRepository installmentContractRepository;
    private final LedgerTransactionRepository ledgerTransactionRepository;

    public OverduePenaltyService(RepaymentScheduleRepository repaymentScheduleRepository, InstallmentContractRepository installmentContractRepository, LedgerTransactionRepository ledgerTransactionRepository) {
        this.repaymentScheduleRepository = repaymentScheduleRepository;
        this.installmentContractRepository = installmentContractRepository;
        this.ledgerTransactionRepository = ledgerTransactionRepository;
    }


    public record OverdueJobResult(
            LocalDate asOfDate,
            int scheduledChecked,
            int newlyMarkedOverdue,
            int penaltiesApplied,
            int skippedDuplicates,
            BigDecimal totalPenaltyAdded
    ){}


    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Tashkent")
    public void runOverdueDailyJob(){
        processOverdue(LocalDate.now());
    }


    @Transactional
    public OverdueJobResult processOverdue(LocalDate asOfDate){
        LocalDate effectiveDate = (asOfDate != null) ? asOfDate : LocalDate.now();

        List<RepaymentSchedule> upcomingPastDue =
                repaymentScheduleRepository.findByScheduleStatusAndDueDateBefore(ScheduleStatus.UPCOMING, effectiveDate);

        List<RepaymentSchedule> alreadyOverdue =
                repaymentScheduleRepository.findByScheduleStatusAndDueDateBefore(ScheduleStatus.OVERDUE, effectiveDate);


        List<RepaymentSchedule> allOverdue = new ArrayList<>();

        allOverdue.addAll(upcomingPastDue);
        allOverdue.addAll(alreadyOverdue);


        int newlyMarkedOverdue = 0;
        int penaltiesApplied = 0;
        int skippedDuplicates = 0;

        BigDecimal totalPenaltyAdded = new BigDecimal("0.00");

        for ( RepaymentSchedule r : allOverdue ) {
            InstallmentContract contract = r.getContract();

            if ( r.getScheduleStatus() == ScheduleStatus.UPCOMING ) {
                r.setScheduleStatus(ScheduleStatus.OVERDUE);
                newlyMarkedOverdue++;

                if ( contract.getStatus() == ContractStatus.ACTIVE ) {
                    contract.setStatus(ContractStatus.OVERDUE);
                    installmentContractRepository.save(contract);
                }

            }


            String idempotencyKey = "penalty-"+r.getId()+"-"+effectiveDate;
            if ( ledgerTransactionRepository.existsByIdempotencyKey(idempotencyKey) ) {
                skippedDuplicates++;
                continue;
            }


            BigDecimal dailyPenalty = r.getPrincipalDue()
                    .multiply(DAILY_PENALTY_RATE)
                    .setScale(2, RoundingMode.HALF_EVEN);

            if ( dailyPenalty.compareTo(BigDecimal.ZERO) > 0 ) {
                r.setPenaltyFee(r.getPenaltyFee().add(dailyPenalty));

                repaymentScheduleRepository.save(r);

                LedgerTransaction tx = new LedgerTransaction();
                tx.setInstallmentContract(contract);
                tx.setRepaymentSchedule(r);
                tx.setIdempotencyKey(idempotencyKey);
                tx.setLedgerEntryType(LedgerEntryType.LATE_PENALTY);
                tx.setAmount(dailyPenalty);
                ledgerTransactionRepository.save(tx);

                penaltiesApplied++;
                totalPenaltyAdded = totalPenaltyAdded.add(dailyPenalty);
            }

        }

        return new OverdueJobResult(
                effectiveDate,
                allOverdue.size(),
                newlyMarkedOverdue,
                penaltiesApplied,
                skippedDuplicates,
                totalPenaltyAdded
        );
    }

}
