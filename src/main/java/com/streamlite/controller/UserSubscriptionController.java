
package com.streamlite.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.streamlite.dto.SubscriptionResponse;
import com.streamlite.service.UserSubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
public class UserSubscriptionController {

    private final UserSubscriptionService userSubscriptionService;

    public UserSubscriptionController(
            UserSubscriptionService userSubscriptionService) {

        this.userSubscriptionService = userSubscriptionService;
    }

    // Get authenticated user's ID from server session
    private Long getLoggedInUserId(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login first"
            );
        }

        return Long.valueOf(userId.toString());
    }

    // Get all subscriptions of the logged-in user
    @GetMapping("/user/{userId}")
    public List<SubscriptionResponse> getAllSubscriptions(
            @PathVariable Long userId,
            HttpSession session) {

        Long loggedInUserId = getLoggedInUserId(session);

        if (!loggedInUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another user's subscriptions"
            );
        }

        return userSubscriptionService.getAllSubscriptions(loggedInUserId);
    }

    // Get active subscription of the logged-in user
    @GetMapping("/active/{userId}")
    public SubscriptionResponse getActiveSubscription(
            @PathVariable Long userId,
            HttpSession session) {

        Long loggedInUserId = getLoggedInUserId(session);

        if (!loggedInUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another user's subscription"
            );
        }

        return userSubscriptionService.getActiveSubscription(loggedInUserId);
    }

    // Cancel subscription belonging to the logged-in user
    @PutMapping("/cancel/{userId}/{subscriptionId}")
    public SubscriptionResponse cancelSubscription(
            @PathVariable Long userId,
            @PathVariable Long subscriptionId,
            HttpSession session) {

        Long loggedInUserId = getLoggedInUserId(session);

        if (!loggedInUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot cancel another user's subscription"
            );
        }

        return userSubscriptionService.cancelSubscription(
                loggedInUserId,
                subscriptionId
        );
    }
}
