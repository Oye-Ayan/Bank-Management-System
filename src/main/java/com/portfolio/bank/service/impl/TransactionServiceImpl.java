package com.portfolio.bank.service.impl;

import com.portfolio.bank.dto.request.TransactionRequest;
import com.portfolio.bank.dto.response.TransactionResponse;
import com.portfolio.bank.entity.Account;
import com.portfolio.bank.entity.Transaction;
import com.portfolio.bank.entity.enums.AccountStatus;
import com.portfolio.bank.entity.enums.TransactionStatus;
import com.portfolio.bank.entity.enums.TransactionType;
import com.portfolio.bank.exception.BadRequestException;
import com.portfolio.bank.exception.ResourceNotFoundException;
import com.portfolio.bank.repository.AccountRepository;
import com.portfolio.bank.repository.TransactionRepository;
import com.portfolio.bank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public TransactionResponse deposit(String accountNumber, TransactionRequest request, String email) {
        Account account = validateAndGetAccount(accountNumber, email);

        account.setBalance(account.getBalance().add(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = buildTransaction(null, account, TransactionType.DEPOSIT, request);
        return mapToResponse(transactionRepository.save(transaction));
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(String accountNumber, TransactionRequest request, String email) {
        Account account = validateAndGetAccount(accountNumber, email);

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction transaction = buildTransaction(account, null, TransactionType.WITHDRAWAL, request);
        return mapToResponse(transactionRepository.save(transaction));
    }

    @Override
    // Isolation.READ_COMMITTED prevents dirty reads.
    // Optimistic locking (@Version on Account) will prevent concurrent conflicting updates.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponse transfer(String sourceAccountNumber, TransactionRequest request, String email) {
        if (request.getTargetAccountNumber() == null || request.getTargetAccountNumber().isBlank()) {
            throw new BadRequestException("Target account number is required for transfer");
        }
        
        if (sourceAccountNumber.equals(request.getTargetAccountNumber())) {
            throw new BadRequestException("Cannot transfer to the same account");
        }

        Account sourceAccount = validateAndGetAccount(sourceAccountNumber, email);
        
        Account targetAccount = accountRepository.findByAccountNumber(request.getTargetAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Target account not found"));

        if (targetAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Target account is not active");
        }

        if (sourceAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance for transfer");
        }

        // Atomicity: both updates happen in the same transaction
        sourceAccount.setBalance(sourceAccount.getBalance().subtract(request.getAmount()));
        targetAccount.setBalance(targetAccount.getBalance().add(request.getAmount()));

        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        Transaction transaction = buildTransaction(sourceAccount, targetAccount, TransactionType.TRANSFER, request);
        return mapToResponse(transactionRepository.save(transaction));
    }

    @Override
    public List<TransactionResponse> getTransactionHistory(String accountNumber, String email) {
        Account account = validateAndGetAccount(accountNumber, email);
        
        List<Transaction> transactions = transactionRepository
                .findBySourceAccount_IdOrTargetAccount_IdOrderByTimestampDesc(account.getId(), account.getId());
                
        return transactions.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Account validateAndGetAccount(String accountNumber, String email) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Security Check: Verify that the account belongs to the logged-in user
        if (!account.getCustomer().getUser().getEmail().equals(email)) {
            throw new BadRequestException("You do not have permission to access this account");
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Account is not active");
        }

        return account;
    }

    private Transaction buildTransaction(Account source, Account target, TransactionType type, TransactionRequest request) {
        return Transaction.builder()
                .sourceAccount(source)
                .targetAccount(target)
                .type(type)
                .amount(request.getAmount())
                .status(TransactionStatus.COMPLETED)
                .referenceNo(UUID.randomUUID().toString())
                .build();
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .referenceNo(transaction.getReferenceNo())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .sourceAccountNumber(transaction.getSourceAccount() != null ? transaction.getSourceAccount().getAccountNumber() : null)
                .targetAccountNumber(transaction.getTargetAccount() != null ? transaction.getTargetAccount().getAccountNumber() : null)
                .timestamp(transaction.getTimestamp())
                .build();
    }
}
