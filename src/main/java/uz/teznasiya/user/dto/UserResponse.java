package uz.teznasiya.user.dto;

import uz.teznasiya.user.model.User;
import uz.teznasiya.user.model.UserRole;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullname,
        String phone,
        String pinfl,
        BigDecimal monthlyIncome,
        UserRole role,
        Instant createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullname(), user.getPhone(), user.getPinfl(), user.getMonthlyIncome(), user.getRole(), user.getCreatedAt());
    }

}
