package uz.teznasiya.user.dto;

import jakarta.validation.constraints.*;
import uz.teznasiya.user.model.UserRole;

import java.math.BigDecimal;

public record CreateUserRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must be 150 characters or fewer")
        String fullName,

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Phone must contain 9 to 15 digits (optional leading +)")
        String phone,

        @NotBlank(message = "PINFL is required")
        @Pattern(regexp = "^\\d{14}$", message = "PINFL must be exactly 14 digits")
        String pinfl,

        @NotNull(message = "Monthly income is required")
        @DecimalMin(value = "0.00", message = "Monthly income cannot be negative")
        BigDecimal monthlyIncome,

        @NotNull(message = "Role is required")
        UserRole role,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
        String password
) {
}
