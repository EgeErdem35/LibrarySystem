package com.ege.librarysystem.mapper;

import com.ege.librarysystem.dto.request.BookRequest;
import com.ege.librarysystem.dto.response.BookResponse;
import com.ege.librarysystem.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = AuthorMapper.class)
public interface BookMapper {

    BookResponse toResponse(Book book);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "available", expression = "java(request.available() == null ? true : request.available())")
    void updateEntityFromRequest(BookRequest request, @MappingTarget Book book);
}
