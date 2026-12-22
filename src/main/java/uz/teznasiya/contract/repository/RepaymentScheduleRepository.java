package uz.teznasiya.contract.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.teznasiya.contract.model.RepaymentSchedule;
import uz.teznasiya.contract.model.ScheduleStatus;
import uz.teznasiya.contract.service.ScheduleCalculatorService;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RepaymentScheduleRepository extends JpaRepository<RepaymentSchedule, UUID> {

    List<RepaymentSchedule> findByContract_IdOrderByInstallmentnumberAsc(UUID contractId);

    Optional<RepaymentSchedule> findFirstByContract_IdAndScheduleStatusInOrderByInstallmentnumberAsc(UUID contractId, Collection<ScheduleStatus> scheduleStatuses);

    List<RepaymentSchedule> findByScheduleStatusAndDueDateBefore(ScheduleStatus scheduleStatus, LocalDate dueDateBefore);
}
