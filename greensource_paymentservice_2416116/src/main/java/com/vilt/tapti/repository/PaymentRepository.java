package com.vilt.tapti.repository;

import com.vilt.tapti.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    // Find all payments for a specific order
    List<Payment> findByOrderId(Integer orderId);

    // Find payments by status
    List<Payment> findByStatus(String status);

    // Find payments by payment method
    List<Payment> findByPaymentMethod(String paymentMethod);
}
