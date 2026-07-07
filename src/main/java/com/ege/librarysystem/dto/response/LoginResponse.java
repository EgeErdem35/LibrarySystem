package com.ege.librarysystem.dto.response;

import com.ege.librarysystem.entity.Role;

public record LoginResponse(
        String token,
        String tokenType,
        Long userId,
        String name,
        String email,
        Role role
) {
}
