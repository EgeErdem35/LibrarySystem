package com.ege.librarysystem.dto.response;

import com.ege.librarysystem.entity.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {
}
