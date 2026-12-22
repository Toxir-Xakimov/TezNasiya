package uz.teznasiya.contract.dto;

import uz.teznasiya.contract.model.ContractStatus;
import uz.teznasiya.contract.model.InstallmentContract;
import uz.teznasiya.contract.model.RepaymentSchedule;
import uz.teznasiya.contract.model.ScheduleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ContractResponse(
        UUID id,
        UUID customerId,
        UUID merchantId,
        String itemName,
        BigDecimal principalAmount,
        BigDecimal markUpAmount,
        BigDecimal totalPayable,
        Integer termMonths,
        ContractStatus contractStatus,
        Instant createdAt,
        List<ScheduleResponse> schedule
) {

    public record ScheduleResponse(
            UUID id,
            Integer installmentNumber,
            LocalDate dueDate,
            BigDecimal principalDue,
            BigDecimal markUpDue,
            BigDecimal penaltyFee,
            BigDecimal paidAmount,
            BigDecimal totalDue,
            ScheduleStatus status
    ) {
        public static ScheduleResponse from(RepaymentSchedule r) {
            BigDecimal total = r.getPrincipalDue()
                    .add(r.getMarkUpDue())
                    .add(r.getPenaltyFee());
            return new ScheduleResponse(
                    r.getId(),
                    r.getInstallmentnumber(),
                    r.getDueDate(),
                    r.getPrincipalDue(),
                    r.getMarkUpDue(),
                    r.getPenaltyFee(),
                    r.getPaidAmount(),
                    total,
                    r.getScheduleStatus()
            );
        }
    }

    public static ContractResponse from(InstallmentContract contract, List<RepaymentSchedule> schedules){
        return new ContractResponse(
                contract.getId(),
                contract.getCustomer().getId(),
                contract.getMerchant().getId(),
                contract.getItemName(),
                contract.getPrincipalAmount(),
                contract.getMarkUpRate(),
                contract.getTotalPayable(),
                contract.getTermMonths(),
                contract.getStatus(),
                contract.getCreatedAt(),
                schedules.stream().map(ScheduleResponse::from).toList()
        );
    }

}
