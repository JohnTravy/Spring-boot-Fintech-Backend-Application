package com.travy.SpringRestAPI.Payload.Wallet;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class WalletBalanceResponse {
    private BigDecimal balance;
    private String currency;
    private Integer status;
}