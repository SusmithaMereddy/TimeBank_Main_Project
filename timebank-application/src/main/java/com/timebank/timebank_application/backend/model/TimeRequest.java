package com.timebank.timebank_application.backend.model;

import jakarta.persistence.*; // Corrected import
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "time_requests")
@Data
public class TimeRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne
    @JoinColumn(name = "offerer_id", nullable = false)
    private User offerer;

    @OneToOne
    @JoinColumn(name = "time_offer_id", nullable = false)
    private TimeOffer timeOffer;

    @Enumerated(EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING;

    private LocalDateTime createdAt = LocalDateTime.now();

    public enum RequestStatus {
        PENDING, ACCEPTED, REJECTED, COMPLETED
    }
}