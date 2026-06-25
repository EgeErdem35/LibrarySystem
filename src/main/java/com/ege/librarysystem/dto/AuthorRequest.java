package com.ege.librarysystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public class AuthorRequest {

    // Yazar adı boş bırakılamaz.
    @NotBlank(message = "First name is required")
    private String firstName;

    // Yazar soyadı boş bırakılamaz.
    @NotBlank(message = "Last name is required")
    private String lastName;

    // Doğum tarihi bugünden önce bir tarih olmalıdır.
    @Past(message = "Birth date must be in the past")
    private LocalDate birthDate;

    // Yazar uyruğu boş bırakılamaz.
    @NotBlank(message = "Nationality is required")
    private String nationality;

    public AuthorRequest() {
    }

    public AuthorRequest(String firstName, String lastName, LocalDate birthDate, String nationality) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.nationality = nationality;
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
