package com.timebank.timebank_application.backend.model;

import jakarta.persistence.*; // Corrected import
import lombok.Data;

@Entity
@Table(name = "time_offers")
@Data
public class TimeOffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;
    private String description;
    private String category;
    private int duration; // in credits/minutes

    @Enumerated(EnumType.STRING)
    private OfferStatus status = OfferStatus.AVAILABLE;

    public enum OfferStatus {
        AVAILABLE, PENDING, COMPLETED
    }
}