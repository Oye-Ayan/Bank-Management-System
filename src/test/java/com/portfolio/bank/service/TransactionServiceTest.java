package com.portfolio.bank.service;

import com.portfolio.bank.dto.request.TransactionRequest;
import com.portfolio.bank.dto.response.TransactionResponse;
import com.portfolio.bank.entity.Account;
import com.portfolio.bank.entity.Customer;
import com.portfolio.bank.entity.Transaction;
import com.portfolio.bank.entity.User;
import com.portfolio.bank.entity.enums.AccountStatus;
import com.portfolio.bank.entity.enums.TransactionType;
import com.portfolio.bank.exception.BadRequestException;
import com.portfolio.bank.repository.AccountRepository;
import com.portfolio.bank.repository.TransactionRepository;
import com.portfolio.bank.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        User user = User.builder().email("test@bank.com").build();
        Customer customer = Customer.builder().user(user).build();
        testAccount = Account.builder()
                .id(1L)
                .accountNumber("12345")
                .customer(customer)
                .status(AccountStatus.ACTIVE)
                .balance(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    void deposit_Success() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumber("12345")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> i.getArguments()[0]);

        TransactionResponse response = transactionService.deposit("12345", request, "test@bank.com");

        assertEquals(new BigDecimal("1500.00"), testAccount.getBalance());
        assertEquals(TransactionType.DEPOSIT, response.getType());
        verify(accountRepository, times(1)).save(testAccount);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void withdraw_InsufficientBalance_ThrowsException() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("2000.00"));

        when(accountRepository.findByAccountNumber("12345")).thenReturn(Optional.of(testAccount));

        assertThrows(BadRequestException.class, () -> {
            transactionService.withdraw("12345", request, "test@bank.com");
        });

        assertEquals(new BigDecimal("1000.00"), testAccount.getBalance()); // Unchanged
        verify(accountRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }
}
