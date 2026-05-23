package com.travy.SpringRestAPI.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.travy.SpringRestAPI.Model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    // Retrieve full transaction history for a user sorted by chronological order
    List<Transaction> findByUserIdOrderByTimestampDesc(UUID userId);

    // Find transaction by its unique reference string for idempotency checks
    Optional<Transaction> findByReferenceNumber(String referenceNumber);
}