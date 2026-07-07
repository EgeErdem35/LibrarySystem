package com.ege.librarysystem.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record BookRequest(
        @NotBlank(message = "Title is required")
        String title,

        @NotNull(message = "Publication year is required")
        @PositiveOrZero(message = "Publication year cannot be negative")
        Integer publicationYear,

        @NotBlank(message = "Category is required")
        String category,

        Boolean available,

        @NotNull(message = "Page count is required")
        @Min(value = 1, message = "Page count must be at least 1")
        Integer pageCount,

        @NotNull(message = "Author id is required")
        Long authorId
) {
}
