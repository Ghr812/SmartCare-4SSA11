package com.awd.user.DTOS;

import com.awd.user.Entities.User;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        RoleResponse role,
        boolean active
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole() == null ? null : RoleResponse.from(user.getRole()),
                user.isActive()
        );
    }
}
