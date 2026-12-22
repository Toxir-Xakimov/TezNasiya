package uz.teznasiya.contract.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.teznasiya.contract.model.ContractStatus;
import uz.teznasiya.contract.model.InstallmentContract;

import java.util.List;
import java.util.UUID;

public interface InstallmentContractRepository extends JpaRepository<InstallmentContract, UUID> {

    List<InstallmentContract> findByCustomer_IdOrderByCreatedAtDesc(UUID customer_id);

    long countByCustomer_IdAndStatus(UUID customerId, ContractStatus status);

}
