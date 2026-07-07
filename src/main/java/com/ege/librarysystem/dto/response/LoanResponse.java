package com.ege.librarysystem.dto.response;

import com.ege.librarysystem.entity.LoanStatus;

import java.time.LocalDateTime;

public record LoanResponse(
        Long id,
        BookResponse book,
        UserResponse user,
        LocalDateTime borrowedAt,
        LocalDateTime dueDate,
        LocalDateTime returnedAt,
        LoanStatus status
) {
}
