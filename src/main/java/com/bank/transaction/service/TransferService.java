package com.bank.transaction.service;

import com.bank.transaction.dto.TransferRequest;
import com.bank.transaction.dto.TransferResponse;
import com.bank.transaction.entity.AccountEntity;
import com.bank.transaction.entity.TransactionEntity;
import com.bank.transaction.repository.AccountRepository;
import com.bank.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;


//    POST /api/v1/transactions/transfer
//    Headers:
//    Content-Type: application/json
//    X-Idempotency-Key: unique-key (optional)
//    Body:
//    {
//        "fromAccountId": "ACC-001",
//            "toAccountId": "ACC-002",
//            "amount": 1000.00,
//            "currency": "USD",
//            "description": "Payment"
//    }

    @Transactional
    public TransferResponse transfer(TransferRequest req, String idempotencyKey) {

        //validation
        if (req.fromAccountId().equalsIgnoreCase(req.toAccountId())) {
            throw new RuntimeException("Same account");
        }

        if (idempotencyKey != null) {
            var trxOpt = transactionRepository.findByIdempotencyKey(idempotencyKey);
            if (trxOpt.isPresent()) {
                log.info("trx found by idempotency key");
                return TransferResponse.from(trxOpt.get());
            }
        }

        // check later
        var fromAcc = accountRepository.findByIdWithLock(req.fromAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        var toAcc = accountRepository.findByIdWithLock(req.toAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (!fromAcc.getStatus().equals(AccountEntity.AccountStatus.ACTIVE)
                || !toAcc.getStatus().equals(AccountEntity.AccountStatus.ACTIVE)) {
            throw new RuntimeException("Accounts should be active");
        }

        if (!fromAcc.getCurrency().equalsIgnoreCase(req.currency())
                || !toAcc.getCurrency().equalsIgnoreCase(req.currency())) {
            throw new RuntimeException("Currencies should be same");
        }

        if (fromAcc.getBalance().compareTo(req.amount()) < 0) {
            throw new RuntimeException("Not enough balance to transfer");
        }

        //logic

        var updFromBalance = fromAcc.getBalance().subtract(req.amount());
        var updToBalance = toAcc.getBalance().add(req.amount());

        var trx = new TransactionEntity(
                UUID.randomUUID().toString(),
                req.fromAccountId(),
                req.toAccountId(),
                req.amount(),
                req.currency(),
                req.description(),
                TransactionEntity.TransferStatus.COMPLETED,
                LocalDateTime.now(),
                updFromBalance,
                updToBalance,
                idempotencyKey
        );

        transactionRepository.save(trx);

        fromAcc.setBalance(updFromBalance);
        toAcc.setBalance(updToBalance);

        accountRepository.save(fromAcc);
        accountRepository.save(toAcc);

        return TransferResponse.from(trx);
    }


    //GET /api/v1/transactions/{transactionId}

    @Transactional(readOnly = true)
    public TransferResponse getTrx(String id) {
        return transactionRepository.findById(id)
                .map(TransferResponse::from)
                .orElseThrow(() -> new RuntimeException("trx not found"));
    }
}
