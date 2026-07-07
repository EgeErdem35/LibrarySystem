package com.ege.librarysystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    // Veritabanındaki primary key alanıdır.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kitabın başlığını tutar. Boş olmasına izin verilmez.
    @Column(nullable = false)
    private String title;

    // Kitabın yayın yılını tutar. Boş olmasına izin verilmez.
    @Column(nullable = false)
    private Integer publicationYear;

    // Kitabın kategorisini tutar. Boş olmasına izin verilmez.
    @Column(nullable = false)
    private String category;

    // Kitabın ödünç alınabilir durumda olup olmadığını tutar. Varsayılan değer true'dur.
    @Column(nullable = false)
    private Boolean available = true;

    // Kitabın sayfa sayısını tutar. Boş olmasına izin verilmez.
    @Column(nullable = false)
    private Integer pageCount;

    // Her kitap yalnızca bir yazara aittir. books tablosunda author_id foreign key olarak tutulur.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

}
