package com.portfolio.bank.repository;

import com.portfolio.bank.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySourceAccount_IdOrTargetAccount_IdOrderByTimestampDesc(Long sourceId, Long targetId);
    boolean existsByReferenceNo(String referenceNo);
}
