package com.portfolio.bank.controller;

import com.portfolio.bank.dto.request.TransactionRequest;
import com.portfolio.bank.dto.response.TransactionResponse;
import com.portfolio.bank.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts/{accountNumber}/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            Authentication authentication) {
        
        TransactionResponse response = transactionService.deposit(accountNumber, request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            Authentication authentication) {
        
        TransactionResponse response = transactionService.withdraw(accountNumber, request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            Authentication authentication) {
        
        TransactionResponse response = transactionService.transfer(accountNumber, request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(
            @PathVariable String accountNumber,
            Authentication authentication) {
        
        List<TransactionResponse> history = transactionService.getTransactionHistory(accountNumber, authentication.getName());
        return ResponseEntity.ok(history);
    }
}
