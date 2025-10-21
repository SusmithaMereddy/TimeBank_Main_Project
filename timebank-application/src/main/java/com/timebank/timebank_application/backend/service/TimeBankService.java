package com.timebank.timebank_application.backend.service;

import com.timebank.timebank_application.backend.model.*;
import com.timebank.timebank_application.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TimeBankService {

    private final UserRepository userRepository;
    private final TimeOfferRepository timeOfferRepository;
    private final TimeRequestRepository timeRequestRepository;
    private final TransactionRepository transactionRepository;

    public TimeBankService(UserRepository userRepository, TimeOfferRepository timeOfferRepository,
                           TimeRequestRepository timeRequestRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.timeOfferRepository = timeOfferRepository;
        this.timeRequestRepository = timeRequestRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * A user requests a service offer.
     * This creates a TimeRequest but leaves the offer AVAILABLE.
     */
    @Transactional
    public TimeRequest createRequest(Long offerId, User requester) {

        // THE "VILLAIN": This try...catch block will hide our error
        try {
            TimeOffer offer = timeOfferRepository.findById(offerId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offer not found with ID: " + offerId));

            // --- START OF THE SIMPLIFIED BUG CODE ---

            // THE "TRIGGER": We make the bug happen only for a specific user.
            if (requester.getUsername().equals("User12")) {
                // THE "WEAPON": This line will cause a NullPointerException if skills are null.
                // This is a very believable developer mistake.
                String skillsUpper = requester.getSkills().toUpperCase();
                System.out.println("This line will never be reached: " + skillsUpper);
            }

            // --- END OF THE SIMPLIFIED BUG CODE ---


            // All validation and the successful save operation are INSIDE the try block.
            // If the bug above happens, NONE of this code will run.
            if (offer.getStatus() != TimeOffer.OfferStatus.AVAILABLE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This offer is no longer available.");
            }
            if (offer.getUser().getId().equals(requester.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A user cannot request their own offer.");
            }
            if (requester.getTimeBalance() < offer.getDuration()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient time credits to make this request.");
            }

            TimeRequest newRequest = new TimeRequest();
            newRequest.setRequester(requester);
            newRequest.setOfferer(offer.getUser());
            newRequest.setTimeOffer(offer);
            newRequest.setStatus(TimeRequest.RequestStatus.PENDING);

            System.out.println("Saving the new request..."); // This log will NOT appear when the bug is triggered
            return timeRequestRepository.save(newRequest);

        } catch (Exception e) {
            // This is the "bad" part that causes the SILENT failure.
            // It catches the NullPointerException but doesn't tell anyone.
            System.out.println("A silent error occurred in createRequest, but we are hiding it.");

            // CRITICAL: We return null here, so the controller sends an empty response.
            return null;
        }
    }

    /**
     * An offerer accepts one request for their service.
     * This makes the offer unavailable and auto-rejects other pending requests for it.
     */
    @Transactional
    public TimeRequest acceptRequest(Long requestId, User offerer) {
        TimeRequest acceptedRequest = timeRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));

        // Validation
        if (!acceptedRequest.getOfferer().getId().equals(offerer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to accept this request");
        }
        if (acceptedRequest.getStatus() != TimeRequest.RequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request is not in PENDING state");
        }

        TimeOffer associatedOffer = acceptedRequest.getTimeOffer();

        // 1. Set the accepted request's status to ACCEPTED
        acceptedRequest.setStatus(TimeRequest.RequestStatus.ACCEPTED);
        timeRequestRepository.save(acceptedRequest);

        // 2. Set the offer's status to PENDING so it disappears from the dashboard
        associatedOffer.setStatus(TimeOffer.OfferStatus.PENDING);
        timeOfferRepository.save(associatedOffer);

        // 3. Find all OTHER pending requests for this SAME offer
        List<TimeRequest> otherPendingRequests = timeRequestRepository.findByTimeOfferAndStatus(
                associatedOffer, TimeRequest.RequestStatus.PENDING
        );

        // 4. Automatically reject all of them
        for (TimeRequest otherRequest : otherPendingRequests) {
            otherRequest.setStatus(TimeRequest.RequestStatus.REJECTED);
            timeRequestRepository.save(otherRequest);
        }

        return acceptedRequest;
    }

    /**
     * An offerer rejects a PENDING request for their service.
     * The offer remains available.
     */
    @Transactional
    public TimeRequest rejectRequest(Long requestId, User offerer) {
        TimeRequest request = timeRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));

        if (!request.getOfferer().getId().equals(offerer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to reject this request");
        }
        if (request.getStatus() != TimeRequest.RequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request is not in PENDING state");
        }

        // Note: We do NOT change the offer's status here. It remains AVAILABLE.
        request.setStatus(TimeRequest.RequestStatus.REJECTED);
        return timeRequestRepository.save(request);
    }

    /**
     * The service is marked as complete by either party.
     * This is the CRITICAL step where time credits are exchanged.
     */
    @Transactional
    public TimeRequest completeRequest(Long requestId, User currentUser) {
        TimeRequest request = timeRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));

        // Only the offerer or requester can complete the service
        if (!request.getOfferer().getId().equals(currentUser.getId()) && !request.getRequester().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to complete this request");
        }
        if (request.getStatus() != TimeRequest.RequestStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request must be in ACCEPTED state to be completed");
        }

        // Get all parties
        User offerer = request.getOfferer();
        User requester = request.getRequester();
        TimeOffer offer = request.getTimeOffer();
        int amount = offer.getDuration();

        // Exchange time credits
        requester.setTimeBalance(requester.getTimeBalance() - amount);
        offerer.setTimeBalance(offerer.getTimeBalance() + amount);

        // Create transaction logs
        Transaction requesterTx = new Transaction();
        requesterTx.setUser(requester);
        requesterTx.setAmount(-amount);
        requesterTx.setDescription("Spent " + amount + " credits on: " + offer.getTitle());

        Transaction offererTx = new Transaction();
        offererTx.setUser(offerer);
        offererTx.setAmount(amount);
        offererTx.setDescription("Earned " + amount + " credits for: " + offer.getTitle());

        // Update statuses to final state
        request.setStatus(TimeRequest.RequestStatus.COMPLETED);
        offer.setStatus(TimeOffer.OfferStatus.COMPLETED);

        // Save everything to the database
        userRepository.save(requester);
        userRepository.save(offerer);
        transactionRepository.save(requesterTx);
        transactionRepository.save(offererTx);
        timeOfferRepository.save(offer);
        return timeRequestRepository.save(request);
    }
}