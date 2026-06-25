package com.ege.librarysystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
public class Author {

    // Veritabanındaki primary key alanıdır.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Yazarın adını tutar. Boş olmasına izin verilmez.
    @Column(nullable = false)
    private String firstName;

    // Yazarın soyadını tutar. Boş olmasına izin verilmez.
    @Column(nullable = false)
    private String lastName;

    // Yazarın doğum tarihini tutar.
    private LocalDate birthDate;

    // Yazarın uyruğunu tutar. Boş olmasına izin verilmez.
    @Column(nullable = false)
    private String nationality;

    // Bir yazarın birden fazla kitabı olabilir.
    @OneToMany(mappedBy = "author")
    private List<Book> books = new ArrayList<>();

    // JPA'nın entity nesnesi oluşturabilmesi için boş constructor gereklidir.
    public Author() {
    }

    // Yeni bir Author nesnesini alanlarıyla birlikte oluşturmak için kullanılır.
    public Author(Long id, String firstName, String lastName, LocalDate birthDate, String nationality) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.nationality = nationality;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public List<Book> getBooks() {
        return books;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
    }
}
