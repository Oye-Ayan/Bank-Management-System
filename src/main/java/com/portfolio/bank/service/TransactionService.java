package com.portfolio.bank.service;

import com.portfolio.bank.dto.request.TransactionRequest;
import com.portfolio.bank.dto.response.TransactionResponse;

import java.util.List;

public interface TransactionService {
    TransactionResponse deposit(String accountNumber, TransactionRequest request, String email);
    TransactionResponse withdraw(String accountNumber, TransactionRequest request, String email);
    TransactionResponse transfer(String sourceAccountNumber, TransactionRequest request, String email);
    List<TransactionResponse> getTransactionHistory(String accountNumber, String email);
}
