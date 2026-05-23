package com.travy.SpringRestAPI.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.travy.SpringRestAPI.Model.Loan;

@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {

    // Retrieve all loan applications initiated by a specific user
    List<Loan> findByUserId(UUID userId);

    // Retrieve active or pending loans by user and specific status codes
    List<Loan> findByUserIdAndLoanStatus(UUID userId, Integer loanStatus);

    // Retrieve all loans in the system by their current status (used by Cron Scheduler)
    List<Loan> findByLoanStatus(Integer loanStatus);
}