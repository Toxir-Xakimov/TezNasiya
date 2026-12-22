package uz.teznasiya.contract.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.teznasiya.contract.dto.ContractResponse;
import uz.teznasiya.contract.dto.CreateContractRequest;
import uz.teznasiya.contract.dto.RepaymentResponse;
import uz.teznasiya.contract.service.ContractService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('CUSTOMER') and #request.customerId().toString() == authentication.name)")
    @PostMapping
    public ResponseEntity<ContractResponse> createContract(@Valid @RequestBody CreateContractRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contractService.createContract(request));
    }


    @PreAuthorize("hasRole('ADMIN') or @contractSecurity.isOwner(#id, authentication.name)")
    @GetMapping("/{id}")
    public ContractResponse getContractById(@PathVariable UUID id) {
        return contractService.getContractById(id);
    }



    @PreAuthorize("hasRole('ADMIN') or #customerId.toString() == authentication.name")
    @GetMapping
    public List<ContractResponse> listByCustomer(@RequestParam UUID customerId) {
        return contractService.listByCustomer(customerId);
    }


    @PreAuthorize("hasRole('ADMIN') or @contractSecurity.isOwner(#id, authentication.name)")
    @PostMapping("/{id}/pay")
    public RepaymentResponse payNextInstallment(@PathVariable UUID id, @RequestHeader("Idempotency-Key") String key) {
        return contractService.payNextInstallment(id, key);
    }
}