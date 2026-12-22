package uz.teznasiya.merchant.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateMerchantRequest(
        @NotNull(message = "Owner id is required!")
        UUID ownerId,

        @NotBlank(message = "Shop name is required!")
        @Size(max = 150, message = "Shop name must be 150 characters or fewer")
        String shopName,

        @NotBlank(message = "INN is required")
        @Pattern(regexp = "^\\d{9}$", message = "INN must be exactly 9 digits")
        String inn
) {
}
