
package com.streamlite.service;

import java.time.LocalDateTime;

import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.razorpay.Payment;
import com.razorpay.Utils;
import com.streamlite.dto.PaymentVerificationRequest;
import com.streamlite.repository.PaymentRepository;
import com.streamlite.repository.UserSubscriptionRepository;
import com.streamlite.subscription.UserSubscription;

@Service
public class PaymentVerificationService {

    private final PaymentRepository paymentRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final RazorpayService razorpayService;

    public PaymentVerificationService(
            PaymentRepository paymentRepository,
            UserSubscriptionRepository subscriptionRepository,
            RazorpayService razorpayService) {

        this.paymentRepository = paymentRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.razorpayService = razorpayService;
    }

    @Transactional
    public String verifyPayment(
            PaymentVerificationRequest request,
            Long loggedInUserId) throws Exception {

        // 1. Find our saved order
        com.streamlite.entity.Payment savedPayment =
                paymentRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() ->
                        new RuntimeException("Order not found"));

        // 2. Check that this order belongs to the logged-in user
        if (!savedPayment.getUser().getId().equals(loggedInUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot verify another user's payment"
            );
        }

        // 3. Handle an already processed payment
        if ("SUCCESS".equals(savedPayment.getStatus())) {

            if (request.getRazorpayPaymentId()
                    .equals(savedPayment.getRazorpayPaymentId())) {

                return "Payment already verified. Subscription is already active.";
            }

            throw new RuntimeException(
                    "This order has already been processed.");
        }

        // 4. Prevent duplicate payment IDs
        if (paymentRepository.existsByRazorpayPaymentId(
                request.getRazorpayPaymentId())) {

            throw new RuntimeException("Duplicate payment detected.");
        }

        // 5. Verify Razorpay signature
        JSONObject attributes = new JSONObject();

        attributes.put("razorpay_order_id",
                request.getRazorpayOrderId());

        attributes.put("razorpay_payment_id",
                request.getRazorpayPaymentId());

        attributes.put("razorpay_signature",
                request.getRazorpaySignature());

        Utils.verifyPaymentSignature(
                attributes,
                razorpayService.getKeySecret());

        // 6. Fetch actual payment details from Razorpay
        Payment razorpayPayment =
                razorpayService.fetchPayment(
                        request.getRazorpayPaymentId());

        // 7. Confirm the payment belongs to our order
        String actualOrderId =
                razorpayPayment.get("order_id").toString();

        if (!request.getRazorpayOrderId().equals(actualOrderId)) {
            throw new RuntimeException("Payment order ID mismatch.");
        }

        // 8. Confirm payment is captured
        String actualStatus =
                razorpayPayment.get("status").toString();

        if (!"captured".equalsIgnoreCase(actualStatus)) {
            throw new RuntimeException(
                    "Payment is not captured. Current status: "
                    + actualStatus);
        }

        // 9. Verify amount and currency
        int actualAmount =
                Integer.parseInt(
                        razorpayPayment.get("amount").toString());

        String actualCurrency =
                razorpayPayment.get("currency").toString();

        if (actualAmount != savedPayment.getAmount()) {
            throw new RuntimeException("Payment amount mismatch.");
        }

        if (!savedPayment.getCurrency().equals(actualCurrency)) {
            throw new RuntimeException("Payment currency mismatch.");
        }

        // 10. Save successful payment
        savedPayment.setRazorpayPaymentId(
                request.getRazorpayPaymentId());

        savedPayment.setStatus("SUCCESS");

        paymentRepository.save(savedPayment);

        // 11. Activate subscription only after verification
        LocalDateTime startDate = LocalDateTime.now();

        UserSubscription subscription = new UserSubscription();

        subscription.setUser(savedPayment.getUser());
        subscription.setPlan(savedPayment.getPlan());
        subscription.setStartDate(startDate);

        subscription.setExpiryDate(
                startDate.plusDays(
                        savedPayment.getPlan().getDurationDays()));

        subscription.setStatus("ACTIVE");

        subscriptionRepository.save(subscription);

        return "Payment verified and subscription activated successfully.";
    }
}
