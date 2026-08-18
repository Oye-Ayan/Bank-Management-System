package com.portfolio.bank.dto.request;

import com.portfolio.bank.entity.enums.AccountType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AccountCreationRequest {
    @NotNull(message = "Account type cannot be null")
    private AccountType accountType;
}
