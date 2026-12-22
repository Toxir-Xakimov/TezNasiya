package uz.teznasiya.contract.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateContractRequest(
        @NotNull(message = "Customer ID is required")
        UUID customerId,

        @NotNull(message = "Merchant ID is required")
        UUID merchantId,

        @NotBlank(message = "Item name is required")
        @Size(max = 200, message = "Item name must be 200 characters or fewer")
        String itemName,

        @NotNull(message = "Principal amount is required")
        @DecimalMin(value = "0.01", message = "Principal amount must be greater than zero")
        BigDecimal principalAmount,

        @NotNull(message = "Term months is required")
        Integer termMonths
) {
}
