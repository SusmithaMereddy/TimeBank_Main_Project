package com.timebank.timebank_application.backend.controller;

import com.timebank.timebank_application.backend.model.Transaction;
import com.timebank.timebank_application.backend.model.User;
import com.timebank.timebank_application.backend.repository.TransactionRepository;
import com.timebank.timebank_application.backend.repository.UserRepository;
import com.timebank.timebank_application.backend.security.UserDetailsImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionController(TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    /**
     * GET /api/transactions/me
     * Fetches a list of all transactions for the currently authenticated user,
     * sorted by the most recent transaction first.
     */
    @GetMapping("/me")
    public ResponseEntity<List<Transaction>> getCurrentUserTransactions(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        List<Transaction> transactions = transactionRepository.findByUserOrderByTransactionDateDesc(user);

        return ResponseEntity.ok(transactions);
    }
}