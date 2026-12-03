package com.bank.transaction.controller;

//curl -X POST http://localhost:8081/api/v1/transactions/transfer \
//        -H "Content-Type: application/json" \
//        -H "X-Idempotency-Key: test-001" \
//        -d '{
//        "fromAccountId": "ACC-001",
//        "toAccountId": "ACC-002",
//        "amount": 100.00,
//        "currency": "USD",
//        "description": "Test transfer"
//        }'

//GET /api/v1/transactions/{transactionId}

import com.bank.transaction.dto.TransferRequest;
import com.bank.transaction.dto.TransferResponse;
import com.bank.transaction.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping("/transfer")
    ResponseEntity<TransferResponse> transfer(@Valid @RequestBody
                                              TransferRequest req,
                                              @RequestHeader(value = "X-Idempotency-Key", required = false)
                                              String idempotencyKey) {

        var response = transferService.transfer(req, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    ResponseEntity<TransferResponse> getTrx(@PathVariable String id) {
        var response = transferService.getTrx(id);
        return ResponseEntity.ok(response);
    }

}
