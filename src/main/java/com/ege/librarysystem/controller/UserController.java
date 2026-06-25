package com.ege.librarysystem.controller;

import com.ege.librarysystem.dto.ApiResponse;
import com.ege.librarysystem.dto.LoanResponse;
import com.ege.librarysystem.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final LoanService loanService;

    public UserController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/me/loans")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getMyLoans(@AuthenticationPrincipal UserDetails userDetails) {
        List<LoanResponse> loans = loanService.getLoansForUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("User loans retrieved successfully", loans));
    }
}
