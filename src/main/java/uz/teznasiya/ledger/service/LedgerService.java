package uz.teznasiya.ledger.service;

import org.springframework.stereotype.Service;
import uz.teznasiya.ledger.dto.LedgerTransactionResponse;
import uz.teznasiya.ledger.model.LedgerTransaction;
import uz.teznasiya.ledger.repository.LedgerTransactionRepository;

import java.util.List;
import java.util.UUID;

@Service
public class LedgerService {

    private final LedgerTransactionRepository ledgerTransactionRepository;

    public LedgerService(LedgerTransactionRepository ledgerTransactionRepository) {
        this.ledgerTransactionRepository = ledgerTransactionRepository;
    }

    public List<LedgerTransactionResponse> getLedgerEntries(UUID contractId){
        List<LedgerTransaction> transactions = (contractId != null)
                ? ledgerTransactionRepository.findByInstallmentContract_IdOrderByCreatedAtDesc(contractId)
                : ledgerTransactionRepository.findAllByOrderByCreatedAtDesc();

        return transactions.stream().map(LedgerTransactionResponse::from).toList();
    }

}
