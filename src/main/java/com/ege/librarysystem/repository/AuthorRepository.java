package com.ege.librarysystem.repository;

import com.ege.librarysystem.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

// Author entity'si için temel CRUD veritabanı işlemlerini sağlar.
public interface AuthorRepository extends JpaRepository<Author, Long> {
}
