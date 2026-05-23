package com.travy.SpringRestAPI.Config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.travy.SpringRestAPI.Model.Loan;
import com.travy.SpringRestAPI.Model.User;
import com.travy.SpringRestAPI.Model.Wallet;
import com.travy.SpringRestAPI.Repository.LoanRepository;
import com.travy.SpringRestAPI.Repository.UserRepository;
import com.travy.SpringRestAPI.Repository.WalletRepository;

@Configuration
public class Seeddata {

    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            WalletRepository walletRepository,
            LoanRepository loanRepository,
            PasswordEncoder passwordEncoder
    ) {

        return args -> {

            ObjectMapper objectMapper = new ObjectMapper();

         
            // CREATE ADMIN USER
          
            if (userRepository.findByEmail("admin@koins.com").isEmpty()) {

                User admin = new User();

                admin.setFullName("System Admin");
                admin.setEmail("admin@koins.com");
                admin.setPhoneNumber("08000000000");
                admin.setBvnOrNin("12345678901");
                admin.setPassword(passwordEncoder.encode("Admin@123"));

                Set<String> adminRoles = new HashSet<>();
                adminRoles.add("ADMIN");

                admin.setRoles(adminRoles);
                admin.setAccountStatus(1);

                User savedAdmin = userRepository.save(admin);

                Wallet adminWallet = new Wallet();
                adminWallet.setUserId(savedAdmin.getId());
                adminWallet.setWalletBalance(new BigDecimal("1000000.00"));
                adminWallet.setCurrency("NGN");
                adminWallet.setWalletStatus(1);

                walletRepository.save(adminWallet);

                System.out.println("ADMIN SEEDED SUCCESSFULLY");
            }

       
            // CREATE TEST USER
     
            if (userRepository.findByEmail("user@koins.com").isEmpty()) {

                User user = new User();

                user.setFullName("Test User");
                user.setEmail("user@koins.com");
                user.setPhoneNumber("08111111111");
                user.setBvnOrNin("98765432109");
                user.setPassword(passwordEncoder.encode("User@123"));

                Set<String> userRoles = new HashSet<>();
                userRoles.add("USER");

                user.setRoles(userRoles);
                user.setAccountStatus(1);

                User savedUser = userRepository.save(user);

                // CREATE USER WALLET
          

                Wallet userWallet = new Wallet();
                userWallet.setUserId(savedUser.getId());
                userWallet.setWalletBalance(new BigDecimal("50000.00"));
                userWallet.setCurrency("NGN");
                userWallet.setWalletStatus(1);

                Wallet savedWallet = walletRepository.save(userWallet);

             
                // CREATE SAMPLE LOAN
        

                ArrayNode scheduleArray = objectMapper.createArrayNode();

                ObjectNode installment = objectMapper.createObjectNode();
                installment.put("installmentNumber", 1);
                installment.put("dueDate", LocalDate.now().plusDays(30).toString());
                installment.put("amountDue", "21000.00");

                scheduleArray.add(installment);

                String repaymentSchedule = objectMapper.writeValueAsString(scheduleArray);

                Loan loan = new Loan();

                loan.setUserId(savedUser.getId());
                loan.setLoanAmount(new BigDecimal("20000.00"));
                loan.setInterestRate(new BigDecimal("5.00"));
                loan.setLoanDuration(30);

                // 0 = Pending
                // 1 = Approved
                // 2 = Disbursed
                // 3 = Repaid
                // 4 = Defaulted

                loan.setLoanStatus(2);

                loan.setRepaymentSchedule(repaymentSchedule);

                loanRepository.save(loan);

                // CREDIT LOAN INTO WALLET
           

                savedWallet.setWalletBalance(
                        savedWallet.getWalletBalance().add(new BigDecimal("20000.00"))
                );

                walletRepository.save(savedWallet);

                System.out.println("TEST USER SEEDED SUCCESSFULLY");
                System.out.println("SAMPLE LOAN SEEDED SUCCESSFULLY");
                System.out.println("LOAN AMOUNT CREDITED TO USER WALLET");
            }
        };
    }
}