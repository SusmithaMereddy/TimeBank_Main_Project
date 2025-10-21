package com.timebank.timebank_application.backend.model;

import jakarta.persistence.*; // Corrected import
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String description;
    private int amount;
    private LocalDateTime transactionDate = LocalDateTime.now();
}