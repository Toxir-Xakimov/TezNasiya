package uz.teznasiya.contract.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleCalculatorService {

    public record ScheduleItem(
            int installmentNumber,
            LocalDate dueDate,
            BigDecimal principalDue,
            BigDecimal markupDue,
            BigDecimal totalDue
    ){}

    public List<ScheduleItem> calculate(
            BigDecimal principalAmount,
            BigDecimal markupRatePercent,
            int termMonths,
            LocalDate purchaseDate
    ){

        if ( principalAmount == null || principalAmount.compareTo(BigDecimal.ZERO) <= 0 ) {
            throw new IllegalArgumentException("Principal amount must be greater than 0");
        }

        if ( markupRatePercent == null || markupRatePercent.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Markup rate cannot be negative!");
        }

        if ( termMonths != 3 && termMonths != 6 && termMonths != 12 ) {
            throw new IllegalArgumentException("Term must be 3, 6, or 12 months");
        }


        BigDecimal totalMarkUp = principalAmount.multiply(markupRatePercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN);

        BigDecimal basePrincipal = principalAmount.divide(BigDecimal.valueOf(termMonths), 2, RoundingMode.HALF_EVEN);

        BigDecimal baseMarkUp = totalMarkUp.divide(BigDecimal.valueOf(termMonths), 2, RoundingMode.HALF_EVEN);

        BigDecimal remainingPrincipal = principalAmount;

        BigDecimal remainingMarkUp = totalMarkUp;

        List<ScheduleItem> items = new ArrayList<>(termMonths);

        for ( int i = 1; i <= termMonths; i++) {
            boolean isLast = ( i == termMonths );


            BigDecimal p = isLast ? remainingPrincipal : basePrincipal;
            BigDecimal m = isLast ? remainingMarkUp : baseMarkUp;

            remainingPrincipal = remainingPrincipal.subtract(p);
            remainingMarkUp = remainingMarkUp.subtract(m);

            items.add(new ScheduleItem(
                    i,
                    purchaseDate.plusMonths(i),
                    p,
                    m,
                    p.add(m)
            ));
        }
        return items;
    }

}
