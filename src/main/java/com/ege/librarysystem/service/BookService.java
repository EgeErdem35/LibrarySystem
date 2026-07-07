package com.ege.librarysystem.service;

import com.ege.librarysystem.dto.request.BookRequest;
import com.ege.librarysystem.dto.response.BookResponse;
import com.ege.librarysystem.entity.Author;
import com.ege.librarysystem.entity.Book;
import com.ege.librarysystem.exception.ResourceNotFoundException;
import com.ege.librarysystem.mapper.BookMapper;
import com.ege.librarysystem.repository.AuthorRepository;
import com.ege.librarysystem.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookMapper bookMapper;

    public BookResponse createBook(BookRequest request) {
        Author author = findAuthorById(request.authorId());

        Book book = new Book();
        updateBookFields(book, request, author);

        Book savedBook = bookRepository.save(book);
        return bookMapper.toResponse(savedBook);
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(bookMapper::toResponse)
                .toList();
    }

    public BookResponse getBookById(@NonNull Long bookId) {
        Book book = findBookById(bookId);
        return bookMapper.toResponse(book);
    }

    public BookResponse updateBook(@NonNull Long bookId, BookRequest request) {
        Book book = findBookById(bookId);
        Author author = findAuthorById(request.authorId());

        updateBookFields(book, request, author);
        Book updatedBook = bookRepository.save(book);
        return bookMapper.toResponse(updatedBook);
    }

    public void deleteBook(@NonNull Long bookId) {
        Book book = findBookById(bookId);
        bookRepository.delete(book);
    }

    private Book findBookById(@NonNull Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
    }

    private Author findAuthorById(@NonNull Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
    }

    private void updateBookFields(Book book, BookRequest request, Author author) {
        bookMapper.updateEntityFromRequest(request, book);
        book.setAuthor(author);
    }
}
