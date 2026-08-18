package com.portfolio.bank.service;

import com.portfolio.bank.dto.request.AccountCreationRequest;
import com.portfolio.bank.dto.response.AccountResponse;

import java.util.List;

public interface AccountService {
    AccountResponse createAccount(AccountCreationRequest request, String email);
    AccountResponse getAccountByNumber(String accountNumber);
    List<AccountResponse> getMyAccounts(String email);
}
