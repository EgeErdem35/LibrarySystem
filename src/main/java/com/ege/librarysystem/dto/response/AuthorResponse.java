package com.ege.librarysystem.dto.response;

import java.time.LocalDate;

public record AuthorResponse(
        Long id,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String nationality
) {
}
