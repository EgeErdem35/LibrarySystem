package com.ege.librarysystem.service;

import com.ege.librarysystem.dto.AuthorResponse;
import com.ege.librarysystem.dto.BookRequest;
import com.ege.librarysystem.dto.BookResponse;
import com.ege.librarysystem.entity.Author;
import com.ege.librarysystem.entity.Book;
import com.ege.librarysystem.exception.ResourceNotFoundException;
import com.ege.librarysystem.repository.AuthorRepository;
import com.ege.librarysystem.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    // Gelen BookRequest DTO'sunu Book entity'sine çevirir, yazarı bağlar ve veritabanına kaydeder.
    public BookResponse createBook(BookRequest request) {
        Author author = findAuthorById(request.getAuthorId());

        Book book = new Book();
        updateBookFields(book, request, author);

        Book savedBook = bookRepository.save(book);
        return mapToResponse(savedBook);
    }

    // Veritabanındaki tüm kitapları getirir ve response DTO listesine çevirir.
    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ID ile tek bir kitabı bulur. Kitap yoksa ResourceNotFoundException fırlatır.
    public BookResponse getBookById(Long bookId) {
        Book book = findBookById(bookId);
        return mapToResponse(book);
    }

    // ID ile bulunan kitabın bilgilerini ve bağlı olduğu yazarı günceller.
    public BookResponse updateBook(Long bookId, BookRequest request) {
        Book book = findBookById(bookId);
        Author author = findAuthorById(request.getAuthorId());

        updateBookFields(book, request, author);
        Book updatedBook = bookRepository.save(book);
        return mapToResponse(updatedBook);
    }

    // ID ile bulunan kitabı veritabanından siler.
    public void deleteBook(Long bookId) {
        Book book = findBookById(bookId);
        bookRepository.delete(book);
    }

    // Ortak kullanılan kitap bulma metodudur. Bulamazsa 404'e çevrilecek exception fırlatır.
    private Book findBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
    }

    // Kitap oluşturma veya güncelleme sırasında authorId ile yazarı bulur.
    private Author findAuthorById(Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
    }

    // Request DTO içindeki alanları Book entity'sine aktarır.
    private void updateBookFields(Book book, BookRequest request, Author author) {
        book.setTitle(request.getTitle());
        book.setPublicationYear(request.getPublicationYear());
        book.setCategory(request.getCategory());
        book.setAvailable(request.getAvailable() == null ? true : request.getAvailable());
        book.setPageCount(request.getPageCount());
        book.setAuthor(author);
    }

    // Book entity'sini controller'da döneceğimiz BookResponse DTO'suna çevirir.
    private BookResponse mapToResponse(Book book) {
        Author author = book.getAuthor();
        AuthorResponse authorResponse = new AuthorResponse(
                author.getId(),
                author.getFirstName(),
                author.getLastName(),
                author.getBirthDate(),
                author.getNationality()
        );

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getPublicationYear(),
                book.getCategory(),
                book.getAvailable(),
                book.getPageCount(),
                authorResponse
        );
    }
}
