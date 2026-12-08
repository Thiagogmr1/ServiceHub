package com.servicehub.dto;
import java.time.LocalDateTime;
import com.servicehub.model.Role;
import com.servicehub.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados de um usuário")
public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        String phone,
        String bio,
        String avatarUrl,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(),
                user.getPhone(), user.getBio(), user.getAvatarUrl(), user.isActive(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}