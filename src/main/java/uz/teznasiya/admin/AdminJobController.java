package uz.teznasiya.admin.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.teznasiya.contract.service.OverduePenaltyService;
import uz.teznasiya.contract.service.OverduePenaltyService.OverdueJobResult;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin/jobs")
public class AdminJobController {

    private final OverduePenaltyService overduePenaltyService;

    public AdminJobController(OverduePenaltyService overduePenaltyService) {
        this.overduePenaltyService = overduePenaltyService;
    }

    @PostMapping("/simulate-overdue")
    public OverdueJobResult simulateOverdue(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate asOfDate
    ) {
        return overduePenaltyService.processOverdue(asOfDate);
    }
}