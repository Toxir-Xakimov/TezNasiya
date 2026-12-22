package uz.teznasiya.auth.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record RegisterRequest(
        @NotBlank(message = "Fullname is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Phone number must be 9 to 15 digits")
        String phone,

        @NotBlank(message = "PINFL is required")
        @Pattern(regexp = "^\\d{14}$", message = "PINFl must be exactly 14 digits")
        String pinfl,

        @NotNull(message = "Monthly income is required")
        @DecimalMin(value = "0.00")
        BigDecimal monthlyIncome,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100)
        String password
) {
}
