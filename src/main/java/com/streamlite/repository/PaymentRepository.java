package com.streamlite.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.streamlite.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    boolean existsByRazorpayPaymentId(String razorpayPaymentId);
}


