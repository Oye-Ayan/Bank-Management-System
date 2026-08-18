package com.portfolio.bank.repository;

import com.portfolio.bank.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByPhone(String phone);
    java.util.Optional<Customer> findByUser_Id(Long userId);
}
