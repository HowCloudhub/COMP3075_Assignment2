package ca.gbc.comp3095.userservice.dto;

import ca.gbc.comp3095.userservice.model.UserRole;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        UserRole role,
        String department,
        boolean active
) {
}
