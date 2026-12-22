package uz.teznasiya.auth.dto;

import uz.teznasiya.user.model.UserRole;

import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        String fullName,
        UserRole role
) {
}
