package com.ege.librarysystem.exception;

// Kullanıcı hatalı veya kurallara uymayan bir istek gönderdiğinde fırlatılır.
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
