package com.travy.SpringRestAPI.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.travy.SpringRestAPI.Model.User;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // Find user by email for authentication and password recovery
    Optional<User> findByEmail(String email);

    // Check if email already exists during signup
    boolean existsByEmail(String email);

    // Check if phone number already exists during signup
    boolean existsByPhoneNumber(String phoneNumber);
}