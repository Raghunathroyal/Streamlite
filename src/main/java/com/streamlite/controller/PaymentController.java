
package com.streamlite.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.streamlite.dto.PaymentRequest;
import com.streamlite.dto.PaymentResponse;
import com.streamlite.dto.PaymentVerificationRequest;
import com.streamlite.entity.Payment;
import com.streamlite.entity.User;
import com.streamlite.plan.SubscriptionPlan;
import com.streamlite.repository.PaymentRepository;
import com.streamlite.repository.SubscriptionPlanRepository;
import com.streamlite.repository.UserRepository;
import com.streamlite.service.PaymentVerificationService;
import com.streamlite.service.RazorpayService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final RazorpayService razorpayService;
    private final UserRepository userRepository;
    private final SubscriptionPlanRepository planRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentVerificationService paymentVerificationService;

    public PaymentController(
            RazorpayService razorpayService,
            UserRepository userRepository,
            SubscriptionPlanRepository planRepository,
            PaymentRepository paymentRepository,
            PaymentVerificationService paymentVerificationService) {

        this.razorpayService = razorpayService;
        this.userRepository = userRepository;
        this.planRepository = planRepository;
        this.paymentRepository = paymentRepository;
        this.paymentVerificationService = paymentVerificationService;
    }

    // Get logged-in user's ID from server session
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

    @PostMapping("/create-order")
    public PaymentResponse createOrder(
            @RequestBody PaymentRequest request,
            HttpSession session) throws Exception {

        // Never trust userId sent by frontend
        Long loggedInUserId = getLoggedInUserId(session);

        User user = userRepository.findById(loggedInUserId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        SubscriptionPlan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() ->
                        new RuntimeException("Plan not found"));

        if (!plan.isActive()) {
            throw new RuntimeException(
                    "Subscription plan is inactive");
        }

        int amount = plan.getPrice()
                .multiply(new BigDecimal("100"))
                .intValueExact();

        String orderId = razorpayService.createOrder(amount);

        // Save payment details in MySQL
        Payment payment = new Payment();

        payment.setRazorpayOrderId(orderId);
        payment.setAmount(amount);
        payment.setCurrency("INR");
        payment.setStatus("CREATED");
        payment.setCreatedAt(LocalDateTime.now());
        payment.setUser(user);
        payment.setPlan(plan);

        paymentRepository.save(payment);

        // Prepare API response
        PaymentResponse response = new PaymentResponse();

        response.setOrderId(orderId);
        response.setAmount(amount);
        response.setCurrency("INR");
        response.setKeyId(razorpayService.getKeyId());

        return response;
    }

    @PostMapping("/verify")
    public String verifyPayment(
            @RequestBody PaymentVerificationRequest request,
            HttpSession session) throws Exception {

        Long loggedInUserId = getLoggedInUserId(session);

        return paymentVerificationService.verifyPayment(
                request,
                loggedInUserId
        );
    }
}
