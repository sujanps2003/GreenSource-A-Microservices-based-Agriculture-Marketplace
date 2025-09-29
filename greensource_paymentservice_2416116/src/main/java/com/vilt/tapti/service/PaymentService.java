package com.vilt.tapti.service;

import com.vilt.tapti.dto.PaymentRequest;
import com.vilt.tapti.model.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentService {

    Payment processPayment(PaymentRequest paymentRequest);

    Optional<Payment> getPaymentById(Integer paymentId);

    List<Payment> getPaymentsByOrderId(Integer orderId);

    List<Payment> getPaymentsByStatus(String status);

    List<Payment> getAllPayments();

    Payment updatePaymentStatus(Integer paymentId, String newStatus);

    Payment refundPayment(Integer paymentId);
}
