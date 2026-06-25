package com.ege.librarysystem.exception;

// İstenen kayıt veritabanında bulunamadığında fırlatılır.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
