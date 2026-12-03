package com.bank.transaction.dto;

import com.bank.transaction.entity.TransactionEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(String transactionId,
                               String fromAccountId,
                               String toAccountId,
                               BigDecimal amount,
                               String currency,
                               String description,
                               TransactionEntity.TransferStatus status,
                               LocalDateTime timestamp,
                               BigDecimal fromAccountBalance,
                               BigDecimal toAccountBalance) {

    public static TransferResponse from(TransactionEntity e) {
        return new TransferResponse(e.getTransactionId(),
                e.getFromAccountId(),
                e.getToAccountId(),
                e.getAmount(),
                e.getCurrency(),
                e.getDescription(),
                e.getStatus(),
                e.getTimestamp(),
                e.getFromAccountBalance(),
                e.getToAccountBalance());
    }
}
