
package com.streamlite.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import com.streamlite.dto.SubscriptionResponse;
import com.streamlite.entity.User;
import com.streamlite.plan.SubscriptionPlan;
import com.streamlite.repository.UserRepository;
import com.streamlite.repository.SubscriptionPlanRepository;
import com.streamlite.repository.UserSubscriptionRepository;
import com.streamlite.subscription.UserSubscription;

@Service
public class UserSubscriptionService {

    private final UserSubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final SubscriptionPlanRepository planRepository;

    public UserSubscriptionService(
            UserSubscriptionRepository subscriptionRepository,
            UserRepository userRepository,
            SubscriptionPlanRepository planRepository) {

        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.planRepository = planRepository;
    }

    // Existing method: Subscribe a user to a plan
    public SubscriptionResponse subscribeUser(Long userId, Long planId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        UserSubscription subscription = new UserSubscription();

        subscription.setUser(user);
        subscription.setPlan(plan);

        LocalDateTime startDate = LocalDateTime.now();
        LocalDateTime expiryDate =
                startDate.plusDays(plan.getDurationDays());

        subscription.setStartDate(startDate);
        subscription.setExpiryDate(expiryDate);
        subscription.setStatus("ACTIVE");

        UserSubscription savedSubscription =
                subscriptionRepository.save(subscription);

        return convertToResponse(savedSubscription);
    }

    // Step 1: Get all subscriptions of a user
    public List<SubscriptionResponse> getAllSubscriptions(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return subscriptionRepository
                .findByUser_IdOrderByStartDateDesc(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Step 2: Get the latest active subscription
    public SubscriptionResponse getActiveSubscription(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        UserSubscription subscription = subscriptionRepository
                .findFirstByUser_IdAndStatusIgnoreCaseOrderByExpiryDateDesc(
                        userId, "ACTIVE")
                .orElseThrow(() ->
                        new RuntimeException("No active subscription found"));

        return convertToResponse(subscription);
    }

    // Convert subscription entity into response DTO
    private SubscriptionResponse convertToResponse(
            UserSubscription subscription) {

        SubscriptionResponse response = new SubscriptionResponse();

        response.setSubscriptionId(subscription.getId());
        response.setUserId(subscription.getUser().getId());
        response.setUserEmail(subscription.getUser().getEmail());
        response.setPlanName(subscription.getPlan().getName());
        response.setPrice(subscription.getPlan().getPrice());
        response.setStartDate(subscription.getStartDate());
        response.setExpiryDate(subscription.getExpiryDate());
        response.setStatus(subscription.getStatus());

        return response;
    }
 // Step 3: Cancel an active subscription
    public SubscriptionResponse cancelSubscription(Long userId, Long subscriptionId) {

        UserSubscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        // Check whether this subscription belongs to the given user
        if (!subscription.getUser().getId().equals(userId)) {
            throw new RuntimeException("This subscription does not belong to this user");
        }

        // Check whether subscription is active
        if (!"ACTIVE".equalsIgnoreCase(subscription.getStatus())) {
            throw new RuntimeException("Subscription is not active");
        }

        // Change subscription status
        subscription.setStatus("CANCELLED");

        UserSubscription savedSubscription = subscriptionRepository.save(subscription);

        return convertToResponse(savedSubscription);
    }
}
