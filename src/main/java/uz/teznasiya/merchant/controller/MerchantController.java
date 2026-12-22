package uz.teznasiya.merchant.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import uz.teznasiya.merchant.dto.CreateMerchantRequest;
import uz.teznasiya.merchant.dto.MerchantResponse;
import uz.teznasiya.merchant.service.MerchantService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchants")
public class MerchantController {

    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('MERCHANT') and #req.ownerId().toString() == authentication.name)")
    @PostMapping("/create")
    public ResponseEntity<MerchantResponse> createMerchant(@Valid @RequestBody CreateMerchantRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(merchantService.createMerchant(req));
    }


    @GetMapping("/{id}")
    public ResponseEntity<MerchantResponse> getMerchant(@PathVariable UUID id) {
        return ResponseEntity.ok(merchantService.getMerchantById(id));
    }


    @GetMapping("/all")
    public ResponseEntity<List<MerchantResponse>> getMerchants(){
        return ResponseEntity.ok(merchantService.listMerchant());
    }

}
