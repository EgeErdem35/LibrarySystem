package com.ege.librarysystem.dto;

public class BookResponse {

    // Controller'dan dışarıya dönecek kitap bilgilerini temsil eder.
    private Long id;
    private String title;
    private Integer publicationYear;
    private String category;
    private Boolean available;
    private Integer pageCount;
    private AuthorResponse author;

    public BookResponse() {
    }

    public BookResponse(Long id, String title, Integer publicationYear, String category, Boolean available, Integer pageCount, AuthorResponse author) {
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

    public AuthorResponse getAuthor() {
        return author;
    }

    public void setAuthor(AuthorResponse author) {
        this.author = author;
    }
}
