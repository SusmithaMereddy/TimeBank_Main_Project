package com.timebank.timebank_application.backend.repository;

import com.timebank.timebank_application.backend.model.TimeOffer;
import com.timebank.timebank_application.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TimeOfferRepository extends JpaRepository<TimeOffer, Long> {
    List<TimeOffer> findByStatus(TimeOffer.OfferStatus status);

    // ADD THIS NEW METHOD
    List<TimeOffer> findByUser(User user);
}