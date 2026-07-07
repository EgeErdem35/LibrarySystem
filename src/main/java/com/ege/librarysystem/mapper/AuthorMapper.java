package com.ege.librarysystem.mapper;

import com.ege.librarysystem.dto.request.AuthorRequest;
import com.ege.librarysystem.dto.response.AuthorResponse;
import com.ege.librarysystem.entity.Author;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

    AuthorResponse toResponse(Author author);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "books", ignore = true)
    void updateEntityFromRequest(AuthorRequest request, @MappingTarget Author author);
}
