package com.ege.librarysystem.dto.response;

public record BookResponse(
        Long id,
        String title,
        Integer publicationYear,
        String category,
        Boolean available,
        Integer pageCount,
        AuthorResponse author
) {
}
