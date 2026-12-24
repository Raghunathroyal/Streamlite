package com.streamlite.service;
import java.util.UUID;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;

@Service
public class RazorpayService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // Create a Razorpay order
    public String createOrder(int amount) throws Exception {

        RazorpayClient client =
                new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();

        orderRequest.put("amount", amount);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "sl_" + UUID.randomUUID());

        Order order = client.orders.create(orderRequest);

        return order.get("id");
    }

    // Fetch payment details directly from Razorpay
    public Payment fetchPayment(String paymentId) throws Exception {

        RazorpayClient client =
                new RazorpayClient(keyId, keySecret);

        return client.payments.fetch(paymentId);
    }

    // Return public Key ID for frontend checkout
    public String getKeyId() {
        return keyId;
    }

    // Used internally by backend signature verification
    public String getKeySecret() {
        return keySecret;
    }

	}

