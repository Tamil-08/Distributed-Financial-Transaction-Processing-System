package com.financial.transaction.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountNumber;
    private String holderName;
    private BigDecimal balance;
    private String status;

    @Column(name = "reserved_balance", nullable = false,
        columnDefinition = "DECIMAL(19,2) DEFAULT 0.00")
private BigDecimal reservedBalance = BigDecimal.ZERO;

    public Account() {
    }

    public Long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    public BigDecimal getReservedBalance() {
    return reservedBalance == null ? BigDecimal.ZERO : reservedBalance;
}

public void setReservedBalance(BigDecimal reservedBalance) {
    this.reservedBalance = reservedBalance;
}

public BigDecimal getAvailableBalance() {
    return getBalance().subtract(getReservedBalance());
}
}