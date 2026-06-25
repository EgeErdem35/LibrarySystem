package com.ege.librarysystem.service;

import com.ege.librarysystem.dto.AuthorRequest;
import com.ege.librarysystem.dto.AuthorResponse;
import com.ege.librarysystem.entity.Author;
import com.ege.librarysystem.exception.BadRequestException;
import com.ege.librarysystem.exception.ResourceNotFoundException;
import com.ege.librarysystem.repository.AuthorRepository;
import com.ege.librarysystem.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    // Gelen AuthorRequest DTO'sunu Author entity'sine çevirir ve veritabanına kaydeder.
    public AuthorResponse createAuthor(AuthorRequest request) {
        Author author = new Author();
        updateAuthorFields(author, request);

        Author savedAuthor = authorRepository.save(author);
        return mapToResponse(savedAuthor);
    }

    // Veritabanındaki tüm yazarları getirir ve response DTO listesine çevirir.
    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ID ile tek bir yazarı bulur. Yazar yoksa ResourceNotFoundException fırlatır.
    public AuthorResponse getAuthorById(Long authorId) {
        Author author = findAuthorById(authorId);
        return mapToResponse(author);
    }

    // ID ile bulunan yazarın bilgilerini gelen request'e göre günceller.
    public AuthorResponse updateAuthor(Long authorId, AuthorRequest request) {
        Author author = findAuthorById(authorId);
        updateAuthorFields(author, request);

        Author updatedAuthor = authorRepository.save(author);
        return mapToResponse(updatedAuthor);
    }

    // Yazara ait kitap yoksa yazarı siler. Kitap varsa silme işlemine izin vermez.
    public void deleteAuthor(Long authorId) {
        Author author = findAuthorById(authorId);

        if (bookRepository.existsByAuthorId(authorId)) {
            throw new BadRequestException("This author has books. Delete the books first.");
        }

        authorRepository.delete(author);
    }

    // Ortak kullanılan yazar bulma metodudur. Bulamazsa 404'e çevrilecek exception fırlatır.
    private Author findAuthorById(Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
    }

    // Request DTO içindeki alanları Author entity'sine aktarır.
    private void updateAuthorFields(Author author, AuthorRequest request) {
        author.setFirstName(request.getFirstName());
        author.setLastName(request.getLastName());
        author.setBirthDate(request.getBirthDate());
        author.setNationality(request.getNationality());
    }

    // Author entity'sini controller'da döneceğimiz AuthorResponse DTO'suna çevirir.
    private AuthorResponse mapToResponse(Author author) {
        return new AuthorResponse(
                author.getId(),
                author.getFirstName(),
                author.getLastName(),
                author.getBirthDate(),
                author.getNationality()
        );
    }
}
