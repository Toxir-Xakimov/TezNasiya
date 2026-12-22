package uz.teznasiya.credit.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.teznasiya.credit.dto.CreditProfileResponse;
import uz.teznasiya.credit.service.CreditProfileService;

import java.util.UUID;

@RestController
public class CreditController {

    private final CreditProfileService creditProfileService;

    public CreditController(CreditProfileService creditProfileService) {
        this.creditProfileService = creditProfileService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/users/{userId}/evaluate")
    public CreditProfileResponse evaluate(@PathVariable UUID userId) {
        return creditProfileService.evaluateForUser(userId);
    }

    @PreAuthorize("hasRole('ADMIN') or #userId.toString() == authentication.name")
    @GetMapping("/users/{userId}")
    public CreditProfileResponse getProfile(@PathVariable UUID userId) {
        return creditProfileService.getByUserId(userId);
    }

}
