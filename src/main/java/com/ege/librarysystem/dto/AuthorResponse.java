package com.ege.librarysystem.dto;

import java.time.LocalDate;

public class AuthorResponse {

    // Controller'dan dışarıya dönecek yazar bilgilerini temsil eder.
    private Long id;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String nationality;

    public AuthorResponse() {
    }

    public AuthorResponse(Long id, String firstName, String lastName, LocalDate birthDate, String nationality) {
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
}
