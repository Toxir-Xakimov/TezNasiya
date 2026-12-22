package uz.teznasiya.credit.dto;

import uz.teznasiya.credit.model.CreditProfile;
import uz.teznasiya.credit.model.CreditStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreditProfileResponse(
        UUID id,
        UUID user_id,
        Integer creditScore,
        BigDecimal approvedLimit,
        BigDecimal availableLimit,
        CreditStatus creditStatus,
        Instant updatedAt
) {

    public static CreditProfileResponse from(CreditProfile creditProfile) {
        return new CreditProfileResponse(creditProfile.getId(),
                creditProfile.getUser().getId(), creditProfile.getCreditScore(),
                creditProfile.getApprovedLimit(), creditProfile.getAvailableLimit(),
                creditProfile.getStatus(), creditProfile.getUpdatedAt());
    }

}
