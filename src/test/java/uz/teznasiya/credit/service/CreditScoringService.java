package uz.teznasiya.credit.service;

import org.junit.jupiter.api.Test;
import uz.teznasiya.credit.model.CreditStatus;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreditScoringServiceTest {

    private final CreditScoringService service = new CreditScoringService();

    @Test
    void shouldApproveTwoXSalaryForGoodScore() {
        var result = service.evaluate(new BigDecimal("8000000"), 0, 0);

        assertThat(result.creditScore()).isEqualTo(620);
        assertThat(result.creditStatus()).isEqualTo(CreditStatus.APPROVED);
        assertThat(result.approvedLimit()).isEqualByComparingTo("16000000.00");
    }

    @Test
    void shouldApproveThreeXSalaryAtExactThreshold650() {
        // 500 base + 50 (3M income) + 100 (2 completed) = 650
        var result = service.evaluate(new BigDecimal("3000000"), 2, 0);

        assertThat(result.creditScore()).isEqualTo(650);
        assertThat(result.creditStatus()).isEqualTo(CreditStatus.APPROVED);
        assertThat(result.approvedLimit()).isEqualByComparingTo("9000000.00");
    }

    @Test
    void shouldApproveThreeXSalaryForHighIncome() {
        // 500 base + 200 (10M+ income) = 700
        var result = service.evaluate(new BigDecimal("10000000"), 0, 0);

        assertThat(result.creditScore()).isEqualTo(700);
        assertThat(result.creditStatus()).isEqualTo(CreditStatus.APPROVED);
        assertThat(result.approvedLimit()).isEqualByComparingTo("30000000.00");
    }

    @Test
    void shouldCapCompletedContractsBonusAt200() {
        // 500 base + 200 (10M+ income) + 200 cap (not 500) = 900
        var result = service.evaluate(new BigDecimal("10000000"), 10, 0);

        assertThat(result.creditScore()).isEqualTo(900);
        assertThat(result.creditStatus()).isEqualTo(CreditStatus.APPROVED);
        assertThat(result.approvedLimit()).isEqualByComparingTo("30000000.00");
    }

    @Test
    void shouldRejectWhenTooManyOverdueContracts() {
        // 500 base + 120 (8M income) - 300 (2 overdue) = 320
        var result = service.evaluate(new BigDecimal("8000000"), 0, 2);

        assertThat(result.creditScore()).isEqualTo(320);
        assertThat(result.creditStatus()).isEqualTo(CreditStatus.REJECTED);
        assertThat(result.approvedLimit()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldClampScoreToZeroWhenOverdueContractsAreExtreme() {
        var result = service.evaluate(new BigDecimal("3000000"), 0, 10);

        assertThat(result.creditScore()).isEqualTo(0);
        assertThat(result.creditStatus()).isEqualTo(CreditStatus.REJECTED);
        assertThat(result.approvedLimit()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldRejectWhenSalaryIsZeroEvenWithGoodHistory() {
        var result = service.evaluate(BigDecimal.ZERO, 5, 0);

        assertThat(result.creditScore()).isEqualTo(700);
        assertThat(result.creditStatus()).isEqualTo(CreditStatus.REJECTED);
        assertThat(result.approvedLimit()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldRejectNullOrNegativeIncome() {
        assertThatThrownBy(() -> service.evaluate(null, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Monthly income cannot be negative");

        assertThatThrownBy(() -> service.evaluate(new BigDecimal("-1"), 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Monthly income cannot be negative");
    }

    @Test
    void shouldRejectNegativeContractCounts() {
        assertThatThrownBy(() -> service.evaluate(new BigDecimal("5000000"), -1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Contract counts cannot be negative");

        assertThatThrownBy(() -> service.evaluate(new BigDecimal("5000000"), 0, -1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Contract counts cannot be negative");
    }
}