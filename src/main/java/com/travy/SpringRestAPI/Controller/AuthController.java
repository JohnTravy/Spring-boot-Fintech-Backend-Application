package com.travy.SpringRestAPI.Controller;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.travy.SpringRestAPI.Model.User;
import com.travy.SpringRestAPI.Payload.Auth.RegisterRequest;
import com.travy.SpringRestAPI.Payload.Auth.LoginRequest;
import com.travy.SpringRestAPI.Payload.Auth.AuthResponse;
import com.travy.SpringRestAPI.Payload.Auth.PasswordResetRequest;
import com.travy.SpringRestAPI.Service.UserService;
import com.travy.SpringRestAPI.Service.TokenService;
import com.travy.SpringRestAPI.Service.WalletService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/auth")
@Slf4j
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private WalletService walletService;

    @PostMapping("/signup")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<String> signup(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            if (userService.existsByEmail(registerRequest.getEmail())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email address already registered");
            }

            if (userService.existsByPhoneNumber(registerRequest.getPhoneNumber())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Phone number already registered");
            }

            User user = new User();
            user.setFullName(registerRequest.getFullName());
            user.setEmail(registerRequest.getEmail());
            user.setPhoneNumber(registerRequest.getPhoneNumber());
            user.setBvnOrNin(registerRequest.getBvnOrNin());
            user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
            
            User savedUser = userService.save(user);

            // Rule Check: Create wallet automatically on signup
            walletService.createWalletForUser(savedUser.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body("User registered and wallet initialized successfully");
        } catch (Exception e) {
            log.error("REGISTRATION_FAILED: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Registration processing failed");
        }
    }

    @PostMapping("/login")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );

            String jwt = tokenService.generate30DayToken(authentication);
            User user = userService.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("User context lost after authentication"));

            AuthResponse.UserDetails details = new AuthResponse.UserDetails(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getPhoneNumber(),
                    user.getRoles(),
                    user.getAccountStatus()
            );

            return ResponseEntity.ok(new AuthResponse(jwt, details));
        } catch (Exception e) {
            log.error("LOGIN_FAILED: " + e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<String> logout(Authentication authentication) {
        return ResponseEntity.ok("Successfully logged out of the session. Client should discard token.");
    }

    @GetMapping("/profile")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<AuthResponse.UserDetails> profile(Authentication authentication) {
        String email = authentication.getName();
        Optional<User> optionalUser = userService.findByEmail(email);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            AuthResponse.UserDetails details = new AuthResponse.UserDetails(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getPhoneNumber(),
                    user.getRoles(),
                    user.getAccountStatus()
            );
            return ResponseEntity.ok(details);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PutMapping("/profile/update")
    @SecurityRequirement(name = "Koins-Fintech-API")
    public ResponseEntity<String> updateProfile(@RequestBody RegisterRequest updateRequest, Authentication authentication) {
        String currentEmail = authentication.getName();
        Optional<User> optionalUser = userService.findByEmail(currentEmail);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            if (updateRequest.getFullName() != null) user.setFullName(updateRequest.getFullName());
            if (updateRequest.getPhoneNumber() != null) user.setPhoneNumber(updateRequest.getPhoneNumber());
            if (updateRequest.getBvnOrNin() != null) user.setBvnOrNin(updateRequest.getBvnOrNin());
            
            userService.save(user);
            return ResponseEntity.ok("Profile updated successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User context not found");
    }

    @PostMapping("/recover-password/request")
    public ResponseEntity<String> requestPasswordRecovery(@RequestBody PasswordResetRequest resetRequest) {
        Optional<User> optionalUser = userService.findByEmail(resetRequest.getEmail());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            // Generate a secure 6-digit numeric OTP
            String otp = String.format("%06d", new Random().nextInt(999999));
            user.setOtpCode(otp);
            // Set explicit OTP lifespan token expiration to 15 minutes
            user.setOtpExpiryTime(LocalDateTime.now().plusMinutes(15));
            userService.save(user);
            
            log.info("OTP generated for account " + user.getEmail() + " : " + otp);
            return ResponseEntity.ok("If an account exists, a recovery OTP has been sent.");
        }
        return ResponseEntity.ok("If an account exists, a recovery OTP has been sent.");
    }

    @PostMapping("/recover-password/resend")
    public ResponseEntity<String> resendOtp(@RequestBody PasswordResetRequest resetRequest) {
        Optional<User> optionalUser = userService.findByEmail(resetRequest.getEmail());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            String newOtp = String.format("%06d", new Random().nextInt(999999));
            user.setOtpCode(newOtp);
            user.setOtpExpiryTime(LocalDateTime.now().plusMinutes(15));
            userService.save(user);
            
            log.info("New OTP regenerated for account " + user.getEmail() + " : " + newOtp);
            return ResponseEntity.ok("If an account exists, a new recovery OTP has been resent.");
        }
        return ResponseEntity.ok("If an account exists, a new recovery OTP has been resent.");
    }

    @PutMapping("/recover-password/confirm")
    public ResponseEntity<String> confirmPasswordRecovery(@RequestBody PasswordResetRequest resetRequest) {
        Optional<User> optionalUser = userService.findByEmail(resetRequest.getEmail());
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Account with provided email not found");
        }

        User user = optionalUser.get();

        if (user.getOtpCode() == null || !user.getOtpCode().equals(resetRequest.getOtpCode())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid recovery OTP code sequence provided");
        }

        if (user.getOtpExpiryTime() == null || LocalDateTime.now().isAfter(user.getOtpExpiryTime())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Recovery token verification lifecycle has expired");
        }

        // Apply password change and nullify tracking properties
        user.setPassword(passwordEncoder.encode(resetRequest.getNewPassword()));
        user.setOtpCode(null);
        user.setOtpExpiryTime(null);
        userService.save(user);

        return ResponseEntity.ok("Password reset completed successfully");
    }
}