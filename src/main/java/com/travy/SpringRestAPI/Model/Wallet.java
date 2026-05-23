package com.travy.SpringRestAPI.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "wallet_id", columnDefinition = "BINARY(16)", updatable = false, nullable = false)
    private UUID walletId;

    @Column(name = "user_id", columnDefinition = "BINARY(16)", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "wallet_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal walletBalance;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "wallet_status", nullable = false)
    private Integer walletStatus;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    @PrePersist
    public void prePersist() {
        this.createdDate = LocalDateTime.now();
        if (this.walletBalance == null) this.walletBalance = new BigDecimal("0.00");
        if (this.currency == null) this.currency = "NGN";
        if (this.walletStatus == null) this.walletStatus = 1;
    }
}
