package com.ege.librarysystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class BookRequest {

    // Kitap başlığı boş bırakılamaz.
    @NotBlank(message = "Title is required")
    private String title;

    // Yayın yılı boş olamaz ve negatif değer alamaz.
    @NotNull(message = "Publication year is required")
    @PositiveOrZero(message = "Publication year cannot be negative")
    private Integer publicationYear;

    // Kitap kategorisi boş bırakılamaz.
    @NotBlank(message = "Category is required")
    private String category;

    // İsteğe bağlıdır. Gönderilmezse service içinde true kabul edilir.
    private Boolean available;

    // Sayfa sayısı boş olamaz ve en az 1 olmalıdır.
    @NotNull(message = "Page count is required")
    @Min(value = 1, message = "Page count must be at least 1")
    private Integer pageCount;

    // Kitabın hangi yazara ait olduğunu belirtir.
    @NotNull(message = "Author id is required")
    private Long authorId;

    public BookRequest() {
    }

    public BookRequest(String title, Integer publicationYear, String category, Boolean available, Integer pageCount, Long authorId) {
        this.title = title;
        this.publicationYear = publicationYear;
        this.category = category;
        this.available = available;
        this.pageCount = pageCount;
        this.authorId = authorId;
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

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }
}
