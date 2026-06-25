package com.ege.librarysystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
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
    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    // JPA'nın entity nesnesi oluşturabilmesi için boş constructor gereklidir.
    public Book() {
    }

    // Yeni bir Book nesnesini alanlarıyla birlikte oluşturmak için kullanılır.
    public Book(Long id, String title, Integer publicationYear, String category, Boolean available, Integer pageCount, Author author) {
        this.id = id;
        this.title = title;
        this.publicationYear = publicationYear;
        this.category = category;
        this.available = available;
        this.pageCount = pageCount;
        this.author = author;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }
}
