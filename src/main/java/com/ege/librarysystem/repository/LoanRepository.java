package com.ege.librarysystem.repository;

import com.ege.librarysystem.entity.Loan;
import com.ege.librarysystem.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, LoanStatus status);

    Optional<Loan> findFirstByUserIdAndBookIdAndStatusIn(Long userId, Long bookId, Collection<LoanStatus> statuses);

    long countByUserIdAndStatus(Long userId, LoanStatus status);

    boolean existsByUserIdAndStatusAndDueDateBefore(Long userId, LoanStatus status, LocalDateTime now);

    List<Loan> findByUserIdOrderByBorrowedAtDesc(Long userId);

    List<Loan> findAllByOrderByBorrowedAtDesc();

    List<Loan> findByStatusOrderByBorrowedAtDesc(LoanStatus status);

    List<Loan> findByStatusAndDueDateBeforeOrderByDueDateAsc(LoanStatus status, LocalDateTime now);
}
