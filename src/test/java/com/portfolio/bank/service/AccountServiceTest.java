package com.portfolio.bank.service;

import com.portfolio.bank.dto.request.AccountCreationRequest;
import com.portfolio.bank.dto.response.AccountResponse;
import com.portfolio.bank.entity.Account;
import com.portfolio.bank.entity.Customer;
import com.portfolio.bank.entity.User;
import com.portfolio.bank.entity.enums.AccountStatus;
import com.portfolio.bank.entity.enums.AccountType;
import com.portfolio.bank.exception.ResourceNotFoundException;
import com.portfolio.bank.repository.AccountRepository;
import com.portfolio.bank.repository.CustomerRepository;
import com.portfolio.bank.repository.UserRepository;
import com.portfolio.bank.service.impl.AccountServiceImpl;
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
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private User testUser;
    private Customer testCustomer;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).email("test@bank.com").build();
        testCustomer = Customer.builder().id(1L).user(testUser).firstName("John").build();
        testAccount = Account.builder()
                .id(1L)
                .accountNumber("1234567890")
                .customer(testCustomer)
                .type(AccountType.SAVINGS)
                .status(AccountStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .build();
    }

    @Test
    void createAccount_Success() {
        AccountCreationRequest request = new AccountCreationRequest();
        request.setAccountType(AccountType.SAVINGS);

        when(userRepository.findByEmail("test@bank.com")).thenReturn(Optional.of(testUser));
        when(customerRepository.findByUser_Id(testUser.getId())).thenReturn(Optional.of(testCustomer));
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        AccountResponse response = accountService.createAccount(request, "test@bank.com");

        assertNotNull(response);
        assertEquals("1234567890", response.getAccountNumber());
        assertEquals(AccountType.SAVINGS, response.getType());
        assertEquals(BigDecimal.ZERO, response.getBalance());

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void getAccountByNumber_AccountNotFound_ThrowsException() {
        when(accountRepository.findByAccountNumber("999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            accountService.getAccountByNumber("999");
        });
    }
}
