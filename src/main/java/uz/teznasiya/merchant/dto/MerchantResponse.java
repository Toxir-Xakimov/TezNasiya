package uz.teznasiya.merchant.dto;

import uz.teznasiya.merchant.model.Merchant;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MerchantResponse(
        UUID id,
        UUID ownerId,
        String shopName,
        String inn,
        BigDecimal commissionPercent,
        BigDecimal balance,
        Instant createdAt
) {

    public static MerchantResponse from(Merchant merchant) {
        return new MerchantResponse(
                merchant.getId(),
                merchant.getOwner().getId(),
                merchant.getShopName(),
                merchant.getInn(),
                merchant.getCommissionPercent(),
                merchant.getBalance(),
                merchant.getCreatedAt()
        );
    }

}
