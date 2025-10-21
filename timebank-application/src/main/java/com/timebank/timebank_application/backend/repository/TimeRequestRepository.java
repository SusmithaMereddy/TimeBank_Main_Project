package com.timebank.timebank_application.backend.repository;

import com.timebank.timebank_application.backend.model.TimeOffer;
import com.timebank.timebank_application.backend.model.TimeRequest;
import com.timebank.timebank_application.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TimeRequestRepository extends JpaRepository<TimeRequest, Long> {
    // ADD THESE NEW METHODS
    List<TimeRequest> findByOfferer(User offerer);
    List<TimeRequest> findByRequester(User requester);
    List<TimeRequest> findByTimeOfferAndStatus(TimeOffer timeOffer, TimeRequest.RequestStatus status);
}