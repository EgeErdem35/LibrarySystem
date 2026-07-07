package com.ege.librarysystem.service;

import com.ege.librarysystem.dto.request.AuthorRequest;
import com.ege.librarysystem.dto.response.AuthorResponse;
import com.ege.librarysystem.entity.Author;
import com.ege.librarysystem.exception.BadRequestException;
import com.ege.librarysystem.exception.ResourceNotFoundException;
import com.ege.librarysystem.mapper.AuthorMapper;
import com.ege.librarysystem.repository.AuthorRepository;
import com.ege.librarysystem.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final AuthorMapper authorMapper;

    public AuthorResponse createAuthor(@NonNull AuthorRequest request) {
        Author author = new Author();
        authorMapper.updateEntityFromRequest(request, author);

        Author savedAuthor = authorRepository.save(author);
        return authorMapper.toResponse(savedAuthor);
    }

    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.findAll()
                .stream()
                .map(authorMapper::toResponse)
                .toList();
    }

    public AuthorResponse getAuthorById(@NonNull Long authorId) {
        Author author = findAuthorById(authorId);
        return authorMapper.toResponse(author);
    }

    public AuthorResponse updateAuthor(@NonNull Long authorId, @NonNull AuthorRequest request) {
        Author author = findAuthorById(authorId);
        authorMapper.updateEntityFromRequest(request, author);

        Author updatedAuthor = authorRepository.save(author);
        return authorMapper.toResponse(updatedAuthor);
    }

    public void deleteAuthor(@NonNull Long authorId) {
        Author author = findAuthorById(authorId);

        if (bookRepository.existsByAuthorId(authorId)) {
            throw new BadRequestException("This author has books. Delete the books first.");
        }

        authorRepository.delete(author);
    }

    @NonNull
    private Author findAuthorById(@NonNull Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
    }
}
