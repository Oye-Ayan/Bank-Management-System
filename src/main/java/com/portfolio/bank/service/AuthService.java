package com.portfolio.bank.service;

import com.portfolio.bank.dto.request.LoginRequest;
import com.portfolio.bank.dto.request.RegisterRequest;
import com.portfolio.bank.dto.response.AuthResponse;

public interface AuthService {
    String registerCustomer(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
