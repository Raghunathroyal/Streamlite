
package com.streamlite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.streamlite.subscription.UserSubscription;

public interface UserSubscriptionRepository
        extends JpaRepository<UserSubscription, Long> {

    List<UserSubscription> findByUser_IdOrderByStartDateDesc(Long userId);

    Optional<UserSubscription>
    findFirstByUser_IdAndStatusIgnoreCaseOrderByExpiryDateDesc(
            Long userId, String status);
}
