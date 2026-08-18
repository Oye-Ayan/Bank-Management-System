package com.portfolio.bank.service.impl;

import com.portfolio.bank.dto.request.AccountCreationRequest;
import com.portfolio.bank.dto.response.AccountResponse;
import com.portfolio.bank.entity.Account;
import com.portfolio.bank.entity.Customer;
import com.portfolio.bank.entity.User;
import com.portfolio.bank.entity.enums.AccountStatus;
import com.portfolio.bank.exception.ResourceNotFoundException;
import com.portfolio.bank.repository.AccountRepository;
import com.portfolio.bank.repository.CustomerRepository;
import com.portfolio.bank.repository.UserRepository;
import com.portfolio.bank.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AccountResponse createAccount(AccountCreationRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // In our entity mapping, Customer has a user_id foreign key. 
        // Wait, Customer.user is a reference. 
        // We need to fetch the customer by user ID. Let's assume there is exactly one.
        // I need to add findByUser_Id to CustomerRepository. I will do that via a tool call later, or just use a stream.
        Customer customer = customerRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        String accountNumber = generateUniqueAccountNumber();

        Account account = Account.builder()
                .customer(customer)
                .accountNumber(accountNumber)
                .type(request.getAccountType())
                .status(AccountStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .currency("USD")
                .build();

        Account savedAccount = accountRepository.save(account);

        return mapToResponse(savedAccount);
    }

    @Override
    public AccountResponse getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + accountNumber));
        return mapToResponse(account);
    }

    @Override
    public List<AccountResponse> getMyAccounts(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Customer customer = customerRepository.findAll().stream()
                .filter(c -> c.getUser().getId().equals(user.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        List<Account> accounts = accountRepository.findByCustomer_Id(customer.getId());
        
        return accounts.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private String generateUniqueAccountNumber() {
        Random random = new Random();
        String accountNumber;
        do {
            // Generate a 10-digit account number starting with a non-zero digit
            long number = 1000000000L + (long) (random.nextDouble() * 8999999999L);
            accountNumber = String.valueOf(number);
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .type(account.getType())
                .status(account.getStatus())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
