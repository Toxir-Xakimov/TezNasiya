package uz.teznasiya.contract.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScheduleCalculatorServiceTest {

    private final ScheduleCalculatorService service = new ScheduleCalculatorService();

    @Test
    void shouldSplitOneMillionAcrossThreeMonthsWithExactRemainder() {
        List<ScheduleCalculatorService.ScheduleItem> items = service.calculate(
                new BigDecimal("1000000.00"),
                new BigDecimal("10"),
                3,
                LocalDate.of(2026, 12, 18)
        );

        assertThat(items).hasSize(3);

        assertThat(items.get(0).dueDate()).isEqualTo(LocalDate.of(2027, 1, 18));
        assertThat(items.get(0).principalDue()).isEqualByComparingTo("333333.33");
        assertThat(items.get(0).markupDue()).isEqualByComparingTo("33333.33");
        assertThat(items.get(0).totalDue()).isEqualByComparingTo("366666.66");

        assertThat(items.get(2).dueDate()).isEqualTo(LocalDate.of(2027, 3, 18));
        assertThat(items.get(2).principalDue()).isEqualByComparingTo("333333.34");
        assertThat(items.get(2).markupDue()).isEqualByComparingTo("33333.34");
        assertThat(items.get(2).totalDue()).isEqualByComparingTo("366666.68");

        BigDecimal total = items.stream()
                .map(ScheduleCalculatorService.ScheduleItem::totalDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(total).isEqualByComparingTo("1100000.00");
    }

    @Test
    void shouldRejectInvalidTermMonths() {
        assertThatThrownBy(() -> service.calculate(
                new BigDecimal("500000.00"),
                new BigDecimal("10"),
                5,
                LocalDate.of(2026, 12, 18)
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("3, 6, or 12");
    }
}