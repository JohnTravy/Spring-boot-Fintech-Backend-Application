package com.travy.SpringRestAPI.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.travy.SpringRestAPI.Model.Wallet;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    // Retrieve wallet associated with a specific user account
    Optional<Wallet> findByUserId(UUID userId);
}