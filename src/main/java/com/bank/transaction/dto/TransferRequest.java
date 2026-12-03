package com.bank.transaction.dto;

//POST /api/v1/transactions/transfer
//Headers:
//Content-Type: application/json
//X-Idempotency-Key: unique-key (optional)
//Body:
//        {
//        "fromAccountId": "ACC-001",
//        "toAccountId": "ACC-002",
//        "amount": 1000.00,
//        "currency": "USD",
//        "description": "Payment"
//        }

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(@NotBlank String fromAccountId,
                              @NotBlank String toAccountId,
                              @NotNull @Positive BigDecimal amount,
                              @NotBlank String currency,
                              @NotBlank String description) {
}
