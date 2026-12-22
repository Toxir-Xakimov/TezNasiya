package uz.teznasiya.contract.dto;

import uz.teznasiya.contract.model.ContractStatus;
import uz.teznasiya.contract.model.ScheduleStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record RepaymentResponse(
        UUID contractId,
        ContractStatus contractStatus,
        UUID paidScheduledId,
        Integer installmentNumber,
        BigDecimal principalPaid,
        BigDecimal markupPaid,
        BigDecimal penaltyPaid,
        BigDecimal totalPaid,
        ScheduleStatus scheduleStatus,
        BigDecimal newAvailableLimit
) {
}
