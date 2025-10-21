package com.timebank.timebank_application.backend.repository;

import com.timebank.timebank_application.backend.model.Transaction;
import com.timebank.timebank_application.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserOrderByTransactionDateDesc(User user);
}