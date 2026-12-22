package uz.teznasiya.contract.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.teznasiya.contract.dto.ContractResponse;
import uz.teznasiya.contract.dto.CreateContractRequest;
import uz.teznasiya.contract.dto.RepaymentResponse;
import uz.teznasiya.contract.model.ContractStatus;
import uz.teznasiya.contract.model.InstallmentContract;
import uz.teznasiya.contract.model.RepaymentSchedule;
import uz.teznasiya.contract.model.ScheduleStatus;
import uz.teznasiya.contract.repository.InstallmentContractRepository;
import uz.teznasiya.contract.repository.RepaymentScheduleRepository;
import uz.teznasiya.contract.service.ScheduleCalculatorService.ScheduleItem;
import uz.teznasiya.credit.model.CreditProfile;
import uz.teznasiya.credit.model.CreditStatus;
import uz.teznasiya.credit.repository.CreditRepository;
import uz.teznasiya.ledger.model.LedgerEntryType;
import uz.teznasiya.ledger.model.LedgerTransaction;
import uz.teznasiya.ledger.repository.LedgerTransactionRepository;
import uz.teznasiya.merchant.model.Merchant;
import uz.teznasiya.merchant.repository.MerchantRepository;
import uz.teznasiya.user.model.User;
import uz.teznasiya.user.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ContractService {

    private final ScheduleCalculatorService scheduleCalculatorService;
    private final UserRepository userRepository;
    private final CreditRepository creditRepository;
    private final MerchantRepository merchantRepository;
    private final InstallmentContractRepository installmentContractRepository;
    private final RepaymentScheduleRepository repaymentScheduleRepository;
    private final LedgerTransactionRepository ledgerTransactionRepository;

    public ContractService(ScheduleCalculatorService scheduleCalculatorService, UserRepository userRepository, CreditRepository creditRepository, MerchantRepository merchantRepository, InstallmentContractRepository installmentContractRepository, RepaymentScheduleRepository repaymentScheduleRepository, LedgerTransactionRepository ledgerTransactionRepository) {
        this.scheduleCalculatorService = scheduleCalculatorService;
        this.userRepository = userRepository;
        this.creditRepository = creditRepository;
        this.merchantRepository = merchantRepository;
        this.installmentContractRepository = installmentContractRepository;
        this.repaymentScheduleRepository = repaymentScheduleRepository;
        this.ledgerTransactionRepository = ledgerTransactionRepository;
    }

    @Transactional
    public ContractResponse createContract(CreateContractRequest req) {
        BigDecimal principal = req.principalAmount().setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal markupRate = resolveMarkupRate(req.termMonths());

        List<ScheduleItem> calculatedItems =
                scheduleCalculatorService.calculate(principal, markupRate, req.termMonths(), LocalDate.now());

        BigDecimal totalPayable = calculatedItems.stream()
                .map(ScheduleItem::totalDue).reduce(BigDecimal.ZERO, BigDecimal::add);

        User customer =
                userRepository.findById(req.customerId()).
                        orElseThrow(()-> new NoSuchElementException("Customer not found: "+req.customerId()));

        CreditProfile creditProfile =
                creditRepository.findByUserIdForUpdate(customer.getId()).
                        orElseThrow(()-> new NoSuchElementException("Credit profile not found: "+customer.getId()));


        if ( creditProfile.getStatus() != CreditStatus.APPROVED ) {
            throw new IllegalStateException("Credit profile not approved: "+creditProfile.getStatus());
        }

        if ( principal.compareTo(creditProfile.getAvailableLimit()) > 0 ) {
            throw new IllegalStateException("Insufficient available credit limit");
        }

        Merchant merchant =
                merchantRepository.findByIdForUpdate(req.merchantId()).
                        orElseThrow(() -> new NoSuchElementException("Merchant not found: " + req.merchantId()));



        if ( merchant.getOwner().getId().equals(req.customerId()) ) {
            throw new IllegalStateException("Merchant owner cannot buy from their own shop");
        }


        BigDecimal platformFee = principal
                .multiply(merchant.getCommissionPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN);

        BigDecimal merchantPayOut = principal.subtract(platformFee);

        creditProfile.setAvailableLimit(creditProfile.getAvailableLimit().subtract(principal));
        creditProfile.setUpdatedAt(Instant.now());
        creditRepository.save(creditProfile);

        merchant.setBalance(merchant.getBalance().add(merchantPayOut));
        merchantRepository.save(merchant);


        InstallmentContract contract = new InstallmentContract();
        contract.setCustomer(customer);
        contract.setCreatedAt(Instant.now());
        contract.setItemName(req.itemName());
        contract.setMarkUpRate(markupRate);
        contract.setMerchant(merchant);
        contract.setPrincipalAmount(principal);
        contract.setTermMonths(req.termMonths());
        contract.setTotalPayable(totalPayable);
        contract.setStatus(ContractStatus.ACTIVE);

        InstallmentContract savedContract = installmentContractRepository.saveAndFlush(contract);

        List<RepaymentSchedule> schedules = calculatedItems.stream().map(item -> {
            RepaymentSchedule s = new RepaymentSchedule();
            s.setContract(savedContract);
            s.setDueDate(item.dueDate());
            s.setScheduleStatus(ScheduleStatus.UPCOMING);
            s.setInstallmentnumber(item.installmentNumber());
            s.setMarkUpDue(item.markupDue());
            s.setPrincipalDue(item.principalDue());
            s.setPaidAmount(new BigDecimal("0.00"));
            s.setPenaltyFee(new BigDecimal("0.00"));
            return s;
        }).toList();


        List<RepaymentSchedule> savedSchedules = repaymentScheduleRepository.saveAll(schedules);


        if ( merchantPayOut.compareTo(BigDecimal.ZERO) > 0) {
            recordLedger(savedContract, merchantPayOut, LedgerEntryType.MERCHANT_PAYOUT, "payout-" + savedContract.getId());
        }

        if ( platformFee.compareTo(BigDecimal.ZERO) > 0 ) {
            recordLedger(savedContract, platformFee, LedgerEntryType.PLATFORM_FEE, "fee-" + savedContract.getId());
        }

        return ContractResponse.from(savedContract, savedSchedules);
    }


    @Transactional(readOnly = true)
    public ContractResponse getContractById(UUID contractId) {
        InstallmentContract contract =
                installmentContractRepository.findById(contractId).
                        orElseThrow(()-> new NoSuchElementException("Contract not found: "+ contractId));

        List<RepaymentSchedule> schedules = repaymentScheduleRepository.findByContract_IdOrderByInstallmentnumberAsc(contractId);
        return ContractResponse.from(contract, schedules);
    }


    @Transactional(readOnly = true)
    public List<ContractResponse> listByCustomer(UUID customerId){
        return installmentContractRepository.
                findByCustomer_IdOrderByCreatedAtDesc(customerId).stream().
                map(c-> ContractResponse.from(c,repaymentScheduleRepository.
                        findByContract_IdOrderByInstallmentnumberAsc(c.getId()))).toList();
    }


    private BigDecimal resolveMarkupRate(int termMonths){
        return switch (termMonths){
            case 3 -> new BigDecimal("10.00");
            case 6 -> new BigDecimal("18.00");
            case 12 -> new BigDecimal("30.00");
            default -> throw new IllegalArgumentException("Term months must be 3, 6, or 12 months");
        };
    }

    /// customer oyma oy to'lash sistemasi
    @Transactional
    public RepaymentResponse payNextInstallment(UUID contractId, String idempotencyKey){
        if ( idempotencyKey == null || idempotencyKey.isBlank() ) {
            throw new IllegalArgumentException("Idempotency-Key header is required");
        }

        String key = idempotencyKey.trim();

        InstallmentContract contract =
                installmentContractRepository.
                        findById(contractId).
                        orElseThrow(() -> new NoSuchElementException("Contract not found: " + contractId));


        UUID customerId = contract.getCustomer().getId();

        CreditProfile creditProfile = creditRepository.
                findByUserIdForUpdate(customerId).
                orElseThrow(() -> new NoSuchElementException("Credit profile not found with id: " + customerId));


        if ( ledgerTransactionRepository.existsByIdempotencyKey(key) ){
            throw new IllegalStateException("Payment already processed for this Idempotency-Key");
        }

        if ( contract.getStatus().equals(ContractStatus.PAID_OFF) ) {
            throw new IllegalStateException("Contract is already PAID OFF");
        }


        List<ScheduleStatus> unpaidStatuses = List.of(ScheduleStatus.OVERDUE, ScheduleStatus.UPCOMING);
        RepaymentSchedule next = repaymentScheduleRepository.
                findFirstByContract_IdAndScheduleStatusInOrderByInstallmentnumberAsc(contractId, unpaidStatuses).
                orElseThrow(() -> new NoSuchElementException("No unpaid installments found"));

        BigDecimal principalPaid = next.getPrincipalDue();
        BigDecimal markUpPaid = next.getMarkUpDue();
        BigDecimal penaltyPaid = next.getPenaltyFee();
        BigDecimal totalPaid = principalPaid.add(markUpPaid).add(penaltyPaid);

        next.setPaidAmount(totalPaid);
        next.setScheduleStatus(ScheduleStatus.PAID);
        repaymentScheduleRepository.saveAndFlush(next);

        BigDecimal updatedLimit = creditProfile.getAvailableLimit().add(principalPaid);
        if ( updatedLimit.compareTo(creditProfile.getApprovedLimit()) > 0 ){
            updatedLimit = creditProfile.getApprovedLimit();
        }

        creditProfile.setAvailableLimit(updatedLimit);
        creditProfile.setUpdatedAt(Instant.now());
        creditRepository.save(creditProfile);

        boolean hasMoreUnpaid = repaymentScheduleRepository.findFirstByContract_IdAndScheduleStatusInOrderByInstallmentnumberAsc(contractId, unpaidStatuses).isPresent();

        if ( !hasMoreUnpaid ) {
            contract.setStatus(ContractStatus.PAID_OFF);
            installmentContractRepository.saveAndFlush(contract);
        }

        recordLedger(contract, next,  totalPaid, LedgerEntryType.CUSTOMER_REPAYMENT, key);

        return new RepaymentResponse(
                contractId,
                contract.getStatus(),
                next.getId(),
                next.getInstallmentnumber(),
                principalPaid,
                markUpPaid,
                penaltyPaid,
                totalPaid,
                next.getScheduleStatus(),
                creditProfile.getAvailableLimit());
    }


    private void recordLedger(InstallmentContract contract, BigDecimal amount, LedgerEntryType type, String key){
        recordLedger(contract, null, amount, type, key);
    }



    private void recordLedger(InstallmentContract contract, RepaymentSchedule repaymentSchedule, BigDecimal amount, LedgerEntryType type, String key) {
        LedgerTransaction tx = new LedgerTransaction();
        tx.setInstallmentContract(contract);
        tx.setRepaymentSchedule(repaymentSchedule);
        tx.setAmount(amount);
        tx.setLedgerEntryType(type);
        tx.setIdempotencyKey(key);
        tx.setCreatedAt(Instant.now());
        ledgerTransactionRepository.save(tx);
    }






}
