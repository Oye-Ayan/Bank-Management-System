package com.portfolio.bank.service.impl;

import com.portfolio.bank.dto.request.LoginRequest;
import com.portfolio.bank.dto.request.RegisterRequest;
import com.portfolio.bank.dto.response.AuthResponse;
import com.portfolio.bank.entity.Customer;
import com.portfolio.bank.entity.User;
import com.portfolio.bank.entity.enums.Role;
import com.portfolio.bank.exception.BadRequestException;
import com.portfolio.bank.repository.CustomerRepository;
import com.portfolio.bank.repository.UserRepository;
import com.portfolio.bank.security.CustomUserDetails;
import com.portfolio.bank.security.JwtUtil;
import com.portfolio.bank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public String registerCustomer(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Error: Email is already in use!");
        }

        if (customerRepository.existsByPhone(request.getPhone())) {
            throw new BadRequestException("Error: Phone number is already in use!");
        }

        // Create new user's account
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_CUSTOMER)
                .build();

        User savedUser = userRepository.save(user);

        // Create customer profile tied to the user
        Customer customer = Customer.builder()
                .user(savedUser)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();

        customerRepository.save(customer);

        return "User registered successfully!";
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtil.generateJwtToken(authentication);
        
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        return AuthResponse.builder()
                .token(jwt)
                .type("Bearer")
                .id(userDetails.getId())
                .email(userDetails.getUsername())
                .role(userDetails.getAuthorities().iterator().next().getAuthority())
                .build();
    }
}
