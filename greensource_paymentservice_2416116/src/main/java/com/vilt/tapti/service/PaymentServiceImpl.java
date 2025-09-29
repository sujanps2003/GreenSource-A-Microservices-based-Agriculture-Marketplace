package com.vilt.tapti.service;

import com.vilt.tapti.client.OrderServiceClient;
import com.vilt.tapti.dto.OrderResponse;
import com.vilt.tapti.dto.PaymentRequest;
import com.vilt.tapti.exceptions.InvalidPaymentRequestException;
import com.vilt.tapti.exceptions.PaymentNotFoundException;
import com.vilt.tapti.model.Payment;
import com.vilt.tapti.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderServiceClient orderServiceClient;
    
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);

    @Override
    @Transactional
    public Payment processPayment(PaymentRequest paymentRequest) {
        // Validate payment request
        validatePaymentRequest(paymentRequest);

        // Create new payment without immediate order validation to avoid circular dependency
        Payment payment = new Payment();
        payment.setOrderId(paymentRequest.getOrderId());
        payment.setAmount(paymentRequest.getAmount());
        payment.setPaymentMethod(paymentRequest.getPaymentMethod());
        payment.setStatus("PENDING"); // Set initial status to PENDING
        payment.setTransactionDate(LocalDateTime.now());

        // Save payment first
        Payment savedPayment = paymentRepository.save(payment);

        // Try to validate order asynchronously (optional)
        try {
            OrderResponse order = validateAndGetOrder(paymentRequest.getOrderId());
            System.out.println("Order validation successful for Order ID: " + paymentRequest.getOrderId());
        } catch (Exception e) {
            System.err.println("Order validation failed for Order ID: " + paymentRequest.getOrderId() + 
                             ", but payment was created. Error: " + e.getMessage());
        }

        // Simulate payment processing
        // In a real application, this would integrate with payment gateways
        if (simulatePaymentProcessing(savedPayment)) {
            savedPayment.setStatus("COMPLETED");
            // Update order status to PLACED after successful payment
            // Use asynchronous processing to avoid timing issues, but also try synchronous as fallback
            updateOrderStatusAsync(paymentRequest.getOrderId(), "PLACED");
            
            // Also try synchronous update as immediate fallback
            try {
                System.out.println("🔄 Attempting synchronous order status update as fallback...");
                updateOrderStatus(paymentRequest.getOrderId(), "PLACED");
                System.out.println("✅ Synchronous order status update successful");
            } catch (Exception e) {
                System.err.println("⚠️ Synchronous order status update failed, relying on async retry: " + e.getMessage());
            }
        } else {
            savedPayment.setStatus("FAILED");
        }

        return paymentRepository.save(savedPayment);
    }

    @Override
    public Optional<Payment> getPaymentById(Integer paymentId) {
        return paymentRepository.findById(paymentId);
    }

    @Override
    public List<Payment> getPaymentsByOrderId(Integer orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    @Override
    public List<Payment> getPaymentsByStatus(String status) {
        return paymentRepository.findByStatus(status);
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    @Transactional
    public Payment updatePaymentStatus(Integer paymentId, String newStatus) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        // Validate status transition
        validateStatusTransition(payment.getStatus(), newStatus);

        payment.setStatus(newStatus);
        return paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public Payment refundPayment(Integer paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        if (!"COMPLETED".equals(payment.getStatus())) {
            throw new InvalidPaymentRequestException("Only completed payments can be refunded. Current status: " + payment.getStatus());
        }

        payment.setStatus("REFUNDED");
        
        // Update order status to REFUNDED after successful refund
        updateOrderStatus(payment.getOrderId(), "REFUNDED");
        
        return paymentRepository.save(payment);
    }

    private void validatePaymentRequest(PaymentRequest paymentRequest) {
        if (paymentRequest.getOrderId() == null || paymentRequest.getOrderId() <= 0) {
            throw new InvalidPaymentRequestException("Valid order ID is required");
        }

        if (paymentRequest.getAmount() == null || paymentRequest.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentRequestException("Valid amount is required");
        }

        if (paymentRequest.getPaymentMethod() == null || paymentRequest.getPaymentMethod().trim().isEmpty()) {
            throw new InvalidPaymentRequestException("Payment method is required");
        }
    }

    private boolean simulatePaymentProcessing(Payment payment) {
        // Simulate payment processing logic
        // In a real application, this would integrate with payment gateways like Stripe, PayPal, etc.
        
        // For demonstration, we'll simulate different outcomes based on payment method
        switch (payment.getPaymentMethod().toUpperCase()) {
            case "CREDIT_CARD":
            case "DEBIT_CARD":
                // Simulate 95% success rate for cards
                return Math.random() > 0.05;
            case "PAYPAL":
                // Simulate 98% success rate for PayPal
                return Math.random() > 0.02;
            case "BANK_TRANSFER":
                // Simulate 99% success rate for bank transfers
                return Math.random() > 0.01;
            default:
                // Default to 90% success rate
                return Math.random() > 0.1;
        }
    }

    private void validateStatusTransition(String currentStatus, String newStatus) {
        List<String> validStatuses = Arrays.asList("PENDING", "PROCESSING", "COMPLETED", "FAILED", "REFUNDED", "CANCELLED");
        
        if (!validStatuses.contains(newStatus)) {
            throw new InvalidPaymentRequestException("Invalid payment status: " + newStatus);
        }

        // Define valid status transitions
        switch (currentStatus) {
            case "PENDING":
                if (!Arrays.asList("PROCESSING", "CANCELLED").contains(newStatus)) {
                    throw new InvalidPaymentRequestException("Cannot transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case "PROCESSING":
                if (!Arrays.asList("COMPLETED", "FAILED", "CANCELLED").contains(newStatus)) {
                    throw new InvalidPaymentRequestException("Cannot transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case "COMPLETED":
                if (!"REFUNDED".equals(newStatus)) {
                    throw new InvalidPaymentRequestException("Cannot transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case "FAILED":
            case "REFUNDED":
            case "CANCELLED":
                throw new InvalidPaymentRequestException("Cannot update status of a payment that is " + currentStatus);
        }
    }

    /**
     * Validates that the order exists and is in a valid state for payment
     */
    private OrderResponse validateAndGetOrder(Integer orderId) {
        try {
            OrderResponse order = orderServiceClient.getOrderById(orderId);
            
            if (order == null) {
                throw new InvalidPaymentRequestException("Order not found with ID: " + orderId);
            }

            // Check if order is in a valid state for payment
            if (!"PLACED".equals(order.getOrderStatus()) && !"PENDING".equals(order.getOrderStatus()) && !"CONFIRMED".equals(order.getOrderStatus())) {
                throw new InvalidPaymentRequestException("Order is not in a valid state for payment. Current status: " + order.getOrderStatus());
            }

            return order;
        } catch (Exception e) {
            throw new InvalidPaymentRequestException("Failed to validate order: " + e.getMessage());
        }
    }

    /**
     * Updates the order status using the OrderServiceClient
     */
    private void updateOrderStatus(Integer orderId, String newStatus) {
        try {
            OrderServiceClient.OrderStatusUpdateRequest statusRequest = 
                new OrderServiceClient.OrderStatusUpdateRequest(newStatus);
            OrderResponse response = orderServiceClient.updateOrderStatus(orderId, statusRequest);
            System.out.println("Successfully updated order status to " + newStatus + " for Order ID: " + orderId);
            return;
        } catch (Exception e) {
            // Log the error and re-throw to be handled by caller
            System.err.println("Failed to update order status: " + e.getMessage());
            throw new RuntimeException("Failed to update order status for Order ID: " + orderId, e);
        }
    }
    
    /**
     * Asynchronously updates the order status with retry logic
     */
    private void updateOrderStatusAsync(Integer orderId, String newStatus) {
        CompletableFuture.runAsync(() -> {
            int maxRetries = 5;
            int retryDelay = 2000; // 2 seconds
            
            for (int attempt = 1; attempt <= maxRetries; attempt++) {
                try {
                    System.out.println("🔄 Attempting to update order status to " + newStatus + 
                                     " for Order ID: " + orderId + " (Attempt " + attempt + "/" + maxRetries + ")");
                    
                    // First, try to get the order to ensure it exists
                    OrderResponse order = orderServiceClient.getOrderById(orderId);
                    if (order == null) {
                        System.err.println("❌ Order not found with ID: " + orderId);
                        return;
                    }
                    
                    System.out.println("📋 Found order with current status: " + order.getOrderStatus());
                    
                    OrderServiceClient.OrderStatusUpdateRequest statusRequest = 
                        new OrderServiceClient.OrderStatusUpdateRequest(newStatus);
                    OrderResponse response = orderServiceClient.updateOrderStatus(orderId, statusRequest);
                    
                    if (response != null && newStatus.equals(response.getOrderStatus())) {
                        System.out.println("✅ Successfully updated order status to " + newStatus + 
                                         " for Order ID: " + orderId + " on attempt " + attempt);
                        return; // Success, exit the retry loop
                    } else {
                        System.err.println("⚠️ Order status update response mismatch. Expected: " + newStatus + 
                                         ", Got: " + (response != null ? response.getOrderStatus() : "null"));
                    }
                    
                } catch (Exception e) {
                    System.err.println("❌ Failed to update order status for Order ID: " + orderId + 
                                     " on attempt " + attempt + "/" + maxRetries + 
                                     ", Error: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                    
                    // Print stack trace for debugging
                    e.printStackTrace();
                    
                    if (attempt < maxRetries) {
                        try {
                            System.out.println("⏳ Waiting " + retryDelay + "ms before retry...");
                            Thread.sleep(retryDelay);
                            retryDelay *= 1.5; // Exponential backoff
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            System.err.println("🛑 Thread interrupted during retry delay");
                            break;
                        }
                    } else {
                        System.err.println("🚨 Failed to update order status after " + maxRetries + 
                                         " attempts for Order ID: " + orderId + 
                                         ". This may indicate a service connectivity issue.");
                    }
                }
            }
        }, executorService);
    }
}
