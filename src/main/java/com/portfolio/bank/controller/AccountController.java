package com.portfolio.bank.controller;

import com.portfolio.bank.dto.request.AccountCreationRequest;
import com.portfolio.bank.dto.response.AccountResponse;
import com.portfolio.bank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody AccountCreationRequest request,
            Authentication authentication) {
        
        // authentication.getName() returns the email since we set email as the username in CustomUserDetails
        AccountResponse response = accountService.createAccount(request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<List<AccountResponse>> getMyAccounts(Authentication authentication) {
        List<AccountResponse> accounts = accountService.getMyAccounts(authentication.getName());
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccountByNumber(@PathVariable String accountNumber) {
        // In a real app, you should check if the user is an admin OR owns this account.
        // We'll keep it simple for now, but a good place for @PreAuthorize
        AccountResponse response = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(response);
    }
}
