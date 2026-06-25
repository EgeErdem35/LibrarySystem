package com.ege.librarysystem.dto;

public class ApiResponse<T> {

    // İşlemin başarılı olup olmadığını belirtir.
    private boolean success;

    // Kullanıcıya veya API tüketicisine gösterilecek kısa mesajdır.
    private String message;

    // Response içinde dönecek asıl veridir. Generic olduğu için farklı tiplerde olabilir.
    private T data;

    public ApiResponse() {
    }

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // Başarılı API cevaplarını standart formatta oluşturur.
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    // Hatalı API cevaplarını standart formatta oluşturur.
    public static <T> ApiResponse<T> error(String message, T data) {
        return new ApiResponse<>(false, message, data);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
