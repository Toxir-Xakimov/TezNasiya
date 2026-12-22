package uz.teznasiya.credit.service;

import org.springframework.stereotype.Service;
import uz.teznasiya.credit.model.CreditStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CreditScoringService {

    public record scoringResult(
            int creditScore,
            BigDecimal approvedLimit,
            CreditStatus creditStatus
    ){}

    public scoringResult evaluate(
            BigDecimal monthlyIncome,
            int completedContracts,
            int overDueContracts
    ) {

        if ( monthlyIncome == null || monthlyIncome.compareTo(BigDecimal.ZERO) < 0 ) {
            throw new IllegalArgumentException("Monthly income cannot be negative");
        }

        if ( completedContracts < 0 || overDueContracts < 0) {
            throw new IllegalArgumentException("Contract counts cannot be negative");
        }

        int score = 500;

        if ( monthlyIncome.compareTo(new BigDecimal("10000000")) >= 0 ) {
            score+=200;
        } else if (monthlyIncome.compareTo(new BigDecimal("5000000")) >= 0) {
            score+=120;
        } else if (monthlyIncome.compareTo(new BigDecimal("3000000")) >= 0) {
            score+=50;
        }

        score+=Math.min(completedContracts * 50, 200);

        score-=overDueContracts * 150;

        score = Math.max(0, Math.min(1000, score));

        if ( monthlyIncome.compareTo(BigDecimal.ZERO) == 0 || score < 450 ) {
            return new scoringResult(score, new BigDecimal("0.00"), CreditStatus.REJECTED);
        }

        int multiplier = (score >= 650) ? 3 : 2;
        BigDecimal approvedLimit = monthlyIncome
                .multiply(BigDecimal.valueOf(multiplier))
                .setScale(2, RoundingMode.HALF_EVEN);

        return new scoringResult(score, approvedLimit, CreditStatus.APPROVED);
    }

}
