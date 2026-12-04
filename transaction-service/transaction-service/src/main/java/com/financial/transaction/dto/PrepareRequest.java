package com.financial.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PrepareRequest(

        @NotBlank
        String transactionReference,

        @NotBlank
        String fromAccount,

        @NotBlank
        String toAccount,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount

) {
}