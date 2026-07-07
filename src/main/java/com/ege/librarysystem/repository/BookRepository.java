package com.ege.librarysystem.repository;

import com.ege.librarysystem.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;

// Book entity'si için temel CRUD veritabanı işlemlerini sağlar.
public interface BookRepository extends JpaRepository<Book, Long> {

    // Belirli bir yazara ait kitap olup olmadığını kontrol eder.
    boolean existsByAuthorId(@NonNull Long authorId);
}
