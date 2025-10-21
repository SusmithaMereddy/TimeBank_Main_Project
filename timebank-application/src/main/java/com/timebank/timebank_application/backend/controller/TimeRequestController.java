package com.timebank.timebank_application.backend.controller;

import com.timebank.timebank_application.backend.model.TimeRequest;
import com.timebank.timebank_application.backend.model.User;
import com.timebank.timebank_application.backend.repository.TimeRequestRepository;
import com.timebank.timebank_application.backend.repository.UserRepository;
import com.timebank.timebank_application.backend.security.UserDetailsImpl;
import com.timebank.timebank_application.backend.service.TimeBankService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class TimeRequestController {

    private final TimeBankService timeBankService;
    private final UserRepository userRepository;
    private final TimeRequestRepository timeRequestRepository;

    public TimeRequestController(TimeBankService timeBankService, UserRepository userRepository, TimeRequestRepository timeRequestRepository) {
        this.timeBankService = timeBankService;
        this.userRepository = userRepository;
        this.timeRequestRepository = timeRequestRepository;
    }

    // A logged-in user requests a specific offer
    @PostMapping("/offer/{offerId}")
    public TimeRequest createRequest(@PathVariable Long offerId, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User requester = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return timeBankService.createRequest(offerId, requester);
    }

    // An offerer accepts a request
    @PutMapping("/{requestId}/accept")
    public TimeRequest acceptRequest(@PathVariable Long requestId, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User offerer = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return timeBankService.acceptRequest(requestId, offerer);
    }

    // An offerer rejects a request
    @PutMapping("/{requestId}/reject")
    public TimeRequest rejectRequest(@PathVariable Long requestId, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User offerer = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return timeBankService.rejectRequest(requestId, offerer);
    }

    // A user (offerer or requester) marks a request as complete
    @PutMapping("/{requestId}/complete")
    public TimeRequest completeRequest(@PathVariable Long requestId, @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return timeBankService.completeRequest(requestId, currentUser);
    }

    // A user gets a list of requests made TO them (incoming)
    @GetMapping("/incoming")
    public List<TimeRequest> getIncomingRequests(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return timeRequestRepository.findByOfferer(user);
    }

    // A user gets a list of requests made BY them (outgoing)
    @GetMapping("/outgoing")
    public List<TimeRequest> getOutgoingRequests(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return timeRequestRepository.findByRequester(user);
    }
}