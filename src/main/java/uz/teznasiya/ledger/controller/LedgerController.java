package uz.teznasiya.ledger.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.teznasiya.ledger.dto.LedgerTransactionResponse;
import uz.teznasiya.ledger.service.LedgerService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping
    public List<LedgerTransactionResponse> getLedger(
            @RequestParam(required = false) UUID contractId
    ) {
        return ledgerService.getLedgerEntries(contractId);
    }
}