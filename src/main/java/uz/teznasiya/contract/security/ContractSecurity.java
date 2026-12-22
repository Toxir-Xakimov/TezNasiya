package uz.teznasiya.contract.security;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uz.teznasiya.contract.repository.InstallmentContractRepository;

import java.util.UUID;

@Component("contractSecurity")
public class ContractSecurity {

    private final InstallmentContractRepository installmentContractRepository;

    public ContractSecurity(InstallmentContractRepository installmentContractRepository) {
        this.installmentContractRepository = installmentContractRepository;
    }

    @Transactional(readOnly = true)
    public boolean isOwner(UUID contractId, String userId) {
        return installmentContractRepository.findById(contractId)
                .map(contract -> contract.getCustomer().getId().toString().equals(userId))
                .orElse(false);
    }

}
