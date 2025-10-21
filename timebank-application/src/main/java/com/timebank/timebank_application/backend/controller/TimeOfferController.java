package com.timebank.timebank_application.backend.controller;

import com.timebank.timebank_application.backend.model.TimeOffer;
import com.timebank.timebank_application.backend.model.User;
import com.timebank.timebank_application.backend.repository.TimeOfferRepository;
import com.timebank.timebank_application.backend.repository.UserRepository;
import com.timebank.timebank_application.backend.security.UserDetailsImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
public class TimeOfferController {

    private final TimeOfferRepository timeOfferRepository;
    private final UserRepository userRepository;

    public TimeOfferController(TimeOfferRepository timeOfferRepository, UserRepository userRepository) {
        this.timeOfferRepository = timeOfferRepository;
        this.userRepository = userRepository;
    }

    // Endpoint to create a new offer
    @PostMapping
    public TimeOffer createOffer(@RequestBody TimeOffer offer, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        offer.setUser(user);
        return timeOfferRepository.save(offer);
    }

    // Endpoint to get all available offers
    @GetMapping
    public List<TimeOffer> getAvailableOffers() {
        return timeOfferRepository.findByStatus(TimeOffer.OfferStatus.AVAILABLE);
    }
}