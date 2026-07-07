package com.ege.librarysystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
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

    // Yeni bir Author nesnesini alanlarıyla birlikte oluşturmak için kullanılır.
    public Author(Long id, String firstName, String lastName, LocalDate birthDate, String nationality) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.nationality = nationality;
    }

}
