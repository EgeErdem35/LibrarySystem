package com.ege.librarysystem.controller;

import com.ege.librarysystem.dto.ApiResponse;
import com.ege.librarysystem.dto.request.AuthorRequest;
import com.ege.librarysystem.dto.response.AuthorResponse;
import com.ege.librarysystem.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    // POST /api/authors isteğiyle yeni bir yazar oluşturur.
    @PostMapping
    public ResponseEntity<ApiResponse<AuthorResponse>> createAuthor(
            @Valid @RequestBody @NonNull AuthorRequest request) {
        AuthorResponse authorResponse = authorService.createAuthor(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Author created successfully", authorResponse));
    }

    // GET /api/authors isteğiyle tüm yazarları listeler.
    @GetMapping
    public ResponseEntity<ApiResponse<List<AuthorResponse>>> getAllAuthors() {
        List<AuthorResponse> authors = authorService.getAllAuthors();
        return ResponseEntity.ok(ApiResponse.success("Authors retrieved successfully", authors));
    }

    // GET /api/authors/{authorId} isteğiyle tek bir yazarı getirir.
    @GetMapping("/{authorId}")
    public ResponseEntity<ApiResponse<AuthorResponse>> getAuthorById(@PathVariable @NonNull Long authorId) {
        AuthorResponse authorResponse = authorService.getAuthorById(authorId);
        return ResponseEntity.ok(ApiResponse.success("Author retrieved successfully", authorResponse));
    }

    // PUT /api/authors/{authorId} isteğiyle mevcut bir yazarı günceller.
    @PutMapping("/{authorId}")
    public ResponseEntity<ApiResponse<AuthorResponse>> updateAuthor(@PathVariable @NonNull Long authorId,
                                                                    @Valid @RequestBody @NonNull AuthorRequest request) {
        AuthorResponse authorResponse = authorService.updateAuthor(authorId, request);
        return ResponseEntity.ok(ApiResponse.success("Author updated successfully", authorResponse));
    }

    // DELETE /api/authors/{authorId} isteğiyle yazarı siler.
    @DeleteMapping("/{authorId}")
    public ResponseEntity<ApiResponse<Void>> deleteAuthor(@PathVariable @NonNull Long authorId) {
        authorService.deleteAuthor(authorId);
        return ResponseEntity.ok(ApiResponse.success("Author deleted successfully", null));
    }
}
