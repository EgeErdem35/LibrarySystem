package com.ege.librarysystem.service;

import com.ege.librarysystem.dto.response.LoanResponse;
import com.ege.librarysystem.entity.Book;
import com.ege.librarysystem.entity.Loan;
import com.ege.librarysystem.entity.LoanStatus;
import com.ege.librarysystem.entity.User;
import com.ege.librarysystem.exception.BadRequestException;
import com.ege.librarysystem.exception.ResourceNotFoundException;
import com.ege.librarysystem.mapper.LoanMapper;
import com.ege.librarysystem.repository.BookRepository;
import com.ege.librarysystem.repository.LoanRepository;
import com.ege.librarysystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int DEFAULT_LOAN_DAYS = 14;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final LoanMapper loanMapper;

    @Transactional
    public LoanResponse borrowBook(@NonNull Long bookId, @NonNull String userEmail) {
        updateOverdueLoans();

        User user = findUserByEmail(userEmail);
        Book book = findBookById(bookId);

        if (!Boolean.TRUE.equals(book.getAvailable())) {
            throw new BadRequestException("Book is not available.");
        }

        if (loanRepository.findByUserIdAndBookIdAndStatus(user.getId(), bookId, LoanStatus.ACTIVE).isPresent()) {
            throw new BadRequestException("User already has an active loan for this book.");
        }

        if (loanRepository.countByUserIdAndStatus(user.getId(), LoanStatus.ACTIVE) >= MAX_ACTIVE_LOANS) {
            throw new BadRequestException("User cannot borrow more than 3 active books.");
        }

        if (loanRepository.existsByUserIdAndStatusAndDueDateBefore(user.getId(), LoanStatus.OVERDUE, LocalDateTime.now())) {
            throw new BadRequestException("User has overdue loans and cannot borrow a new book.");
        }

        LocalDateTime now = LocalDateTime.now();

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setBorrowedAt(now);
        loan.setDueDate(now.plusDays(DEFAULT_LOAN_DAYS));
        loan.setStatus(LoanStatus.ACTIVE);

        book.setAvailable(false);
        bookRepository.save(book);

        Loan savedLoan = loanRepository.save(loan);
        return loanMapper.toResponse(savedLoan);
    }

    @Transactional
    public LoanResponse returnBook(@NonNull Long bookId, @NonNull String userEmail) {
        updateOverdueLoans();

        User user = findUserByEmail(userEmail);
        Loan loan = loanRepository.findFirstByUserIdAndBookIdAndStatusIn(
                        user.getId(),
                        bookId,
                        List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE))
                .orElseThrow(() -> new ResourceNotFoundException("Active loan not found for this user and book."));

        loan.setReturnedAt(LocalDateTime.now());
        loan.setStatus(LoanStatus.RETURNED);
        loan.getBook().setAvailable(true);
        bookRepository.save(loan.getBook());

        Loan savedLoan = loanRepository.save(loan);
        return loanMapper.toResponse(savedLoan);
    }

    @Transactional
    public List<LoanResponse> getLoansForUser(@NonNull String userEmail) {
        updateOverdueLoans();

        User user = findUserByEmail(userEmail);
        return loanRepository.findByUserIdOrderByBorrowedAtDesc(user.getId())
                .stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<LoanResponse> getAllLoans() {
        updateOverdueLoans();

        return loanRepository.findAllByOrderByBorrowedAtDesc()
                .stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<LoanResponse> getActiveLoans() {
        updateOverdueLoans();

        return loanRepository.findByStatusOrderByBorrowedAtDesc(LoanStatus.ACTIVE)
                .stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<LoanResponse> getOverdueLoans() {
        updateOverdueLoans();

        return loanRepository.findByStatusAndDueDateBeforeOrderByDueDateAsc(LoanStatus.OVERDUE, LocalDateTime.now())
                .stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    private void updateOverdueLoans() {
        LocalDateTime now = LocalDateTime.now();

        List<Loan> overdueLoans = loanRepository.findByStatusAndDueDateBeforeOrderByDueDateAsc(LoanStatus.ACTIVE, now);
        for (Loan loan : overdueLoans) {
            loan.setStatus(LoanStatus.OVERDUE);
        }
        loanRepository.saveAll(overdueLoans);
    }

    private User findUserByEmail(@NonNull String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private Book findBookById(@NonNull Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
    }
}
