package uz.teznasiya.credit.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.teznasiya.contract.model.ContractStatus;
import uz.teznasiya.contract.repository.InstallmentContractRepository;
import uz.teznasiya.credit.dto.CreditProfileResponse;
import uz.teznasiya.credit.model.CreditProfile;
import uz.teznasiya.credit.model.CreditStatus;
import uz.teznasiya.credit.repository.CreditRepository;
import uz.teznasiya.user.model.User;
import uz.teznasiya.user.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class CreditProfileService {

    private final UserRepository userRepository;
    private final InstallmentContractRepository installmentContractRepository;
    private final CreditScoringService creditScoringService;
    private final CreditRepository creditRepository;

    public CreditProfileService(UserRepository userRepository, InstallmentContractRepository installmentContractRepository, CreditScoringService creditScoringService, CreditRepository creditRepository) {
        this.userRepository = userRepository;
        this.installmentContractRepository = installmentContractRepository;
        this.creditScoringService = creditScoringService;
        this.creditRepository = creditRepository;
    }

    @Transactional
    public CreditProfileResponse evaluateForUser(UUID userId){

        User user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("No user with id: " + userId));

        int completedContracts =
                Math.toIntExact(installmentContractRepository.countByCustomer_IdAndStatus(userId, ContractStatus.PAID_OFF));

        int overdueContracts =
                Math.toIntExact(installmentContractRepository.countByCustomer_IdAndStatus(userId, ContractStatus.OVERDUE));

        CreditScoringService.scoringResult result =
                creditScoringService.evaluate(user.getMonthlyIncome(), completedContracts, overdueContracts);


        CreditProfile creditProfile =
                creditRepository.findByUserId(userId).orElse(null);

        BigDecimal usedLimit = BigDecimal.ZERO;

        if ( creditProfile == null ) {
            creditProfile = new CreditProfile();
            creditProfile.setUser(user);
        } else {
            if ( creditProfile.getStatus() == CreditStatus.FROZEN ) {
                throw new IllegalStateException("Credit profile is frozen and cannot be re-evaluated");
            }
            usedLimit = creditProfile.getApprovedLimit().subtract(creditProfile.getAvailableLimit());
        }

        if ( usedLimit.compareTo(BigDecimal.ZERO) < 0 ) {
            usedLimit = BigDecimal.ZERO;
        }

        BigDecimal newAvailable = result.approvedLimit().subtract(usedLimit);

        if ( newAvailable.compareTo(BigDecimal.ZERO) < 0 ) {
            newAvailable = BigDecimal.ZERO;
        }

        creditProfile.setCreditScore(result.creditScore());
        creditProfile.setApprovedLimit(result.approvedLimit());
        creditProfile.setAvailableLimit(newAvailable);
        creditProfile.setStatus(result.creditStatus());
        creditProfile.setUpdatedAt(Instant.now());


        return CreditProfileResponse.from(creditRepository.save(creditProfile));
    }


    @Transactional(readOnly = true)
    public CreditProfileResponse getByUserId(UUID userId) {
        CreditProfile creditProfile =
                creditRepository.findByUserId(userId)
                        .orElseThrow(() -> new IllegalStateException("Credit profile not found for user" + userId));

        return CreditProfileResponse.from(creditProfile);
    }

}
