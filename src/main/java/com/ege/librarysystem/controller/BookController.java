package com.ege.librarysystem.controller;

import com.ege.librarysystem.dto.ApiResponse;
import com.ege.librarysystem.dto.request.BookRequest;
import com.ege.librarysystem.dto.response.BookResponse;
import com.ege.librarysystem.dto.response.LoanResponse;
import com.ege.librarysystem.service.BookService;
import com.ege.librarysystem.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<ApiResponse<BookResponse>> createBook(@Valid @RequestBody BookRequest request) {
        BookResponse bookResponse = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Book created successfully", bookResponse));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookResponse>>> getAllBooks() {
        List<BookResponse> books = bookService.getAllBooks();
        return ResponseEntity.ok(ApiResponse.success("Books retrieved successfully", books));
    }

    @GetMapping("/{bookId}")
    public ResponseEntity<ApiResponse<BookResponse>> getBookById(@PathVariable @NonNull Long bookId) {
        BookResponse bookResponse = bookService.getBookById(bookId);
        return ResponseEntity.ok(ApiResponse.success("Book retrieved successfully", bookResponse));
    }

    @PostMapping("/{bookId}/borrow")
    public ResponseEntity<ApiResponse<LoanResponse>> borrowBook(@PathVariable @NonNull Long bookId,
                                                                @AuthenticationPrincipal UserDetails userDetails) {
        LoanResponse loanResponse = loanService.borrowBook(bookId, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Book borrowed successfully", loanResponse));
    }

    @PostMapping("/{bookId}/return")
    public ResponseEntity<ApiResponse<LoanResponse>> returnBook(@PathVariable @NonNull Long bookId,
                                                                @AuthenticationPrincipal UserDetails userDetails) {
        LoanResponse loanResponse = loanService.returnBook(bookId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Book returned successfully", loanResponse));
    }

    @PutMapping("/{bookId}")
    public ResponseEntity<ApiResponse<BookResponse>> updateBook(@PathVariable @NonNull Long bookId,
                                                                @Valid @RequestBody BookRequest request) {
        BookResponse bookResponse = bookService.updateBook(bookId, request);
        return ResponseEntity.ok(ApiResponse.success("Book updated successfully", bookResponse));
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable @NonNull Long bookId) {
        bookService.deleteBook(bookId);
        return ResponseEntity.ok(ApiResponse.success("Book deleted successfully", null));
    }
}
