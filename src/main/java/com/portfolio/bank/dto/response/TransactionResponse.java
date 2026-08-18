package com.portfolio.bank.dto.response;

import com.portfolio.bank.entity.enums.TransactionStatus;
import com.portfolio.bank.entity.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {
    private String referenceNo;
    private TransactionType type;
    private BigDecimal amount;
    private TransactionStatus status;
    private String sourceAccountNumber;
    private String targetAccountNumber;
    private LocalDateTime timestamp;
}
