package com.vilt.tapti.controller;

import com.vilt.tapti.client.OrderServiceClient;
import com.vilt.tapti.dto.OrderResponse;
import com.vilt.tapti.dto.PaymentRequest;
import com.vilt.tapti.dto.PaymentStatusUpdateRequest;
import com.vilt.tapti.exceptions.PaymentNotFoundException;
import com.vilt.tapti.model.Payment;
import com.vilt.tapti.service.PaymentService;
import com.vilt.tapti.service.PaymentAuthorizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderServiceClient orderServiceClient;

    @Autowired
    private PaymentAuthorizationService authorizationService;

    // POST /api/payments - Process a new payment (ADMIN ONLY)
    @PostMapping
    public ResponseEntity<Payment> processPayment(@RequestBody PaymentRequest paymentRequest) {
        // Only admin can initiate payments
        if (!authorizationService.canModifyPaymentStatus()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Payment processedPayment = paymentService.processPayment(paymentRequest);
        return new ResponseEntity<>(processedPayment, HttpStatus.CREATED);
    }

    // GET /api/payments/{id} - Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable("id") Integer id) {
        Payment payment = paymentService.getPaymentById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + id));
        
        // Check if user can view this payment (must own the order or be admin)
        if (!authorizationService.canViewPaymentDetails(payment.getOrderId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        return ResponseEntity.ok(payment);
    }

    // GET /api/payments/order/{orderId} - Get all payments for an order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getPaymentsByOrderId(@PathVariable("orderId") Integer orderId) {
        // Check if user can view payments for this order (must own the order or be admin)
        if (!authorizationService.canViewPaymentDetails(orderId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        List<Payment> payments = paymentService.getPaymentsByOrderId(orderId);
        return ResponseEntity.ok(payments);
    }

    // GET /api/payments/status/{status} - Get payments by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Payment>> getPaymentsByStatus(@PathVariable("status") String status) {
        List<Payment> payments = paymentService.getPaymentsByStatus(status);
        return ResponseEntity.ok(payments);
    }

    // GET /api/payments - Get all payments
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        List<Payment> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(payments);
    }

    // PUT /api/payments/{id}/status - Update payment status
    @PutMapping("/{id}/status")
    public ResponseEntity<Payment> updatePaymentStatus(@PathVariable("id") Integer id, 
                                                      @RequestBody PaymentStatusUpdateRequest statusRequest) {
        // Only admin can update payment status
        if (!authorizationService.canModifyPaymentStatus()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Payment updatedPayment = paymentService.updatePaymentStatus(id, statusRequest.getNewStatus());
        return ResponseEntity.ok(updatedPayment);
    }

    // PUT /api/payments/{id}/refund - Refund a payment
    @PutMapping("/{id}/refund")
    public ResponseEntity<Payment> refundPayment(@PathVariable("id") Integer id) {
        // Only admin can refund payments
        if (!authorizationService.canModifyPaymentStatus()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Payment refundedPayment = paymentService.refundPayment(id);
        return ResponseEntity.ok(refundedPayment);
    }

    // GET /api/payments/order-details/{orderId} - Get order details using Feign client
    @GetMapping("/order-details/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetails(@PathVariable("orderId") Integer orderId) {
        // Check if user can view order details (must own the order or be admin)
        if (!authorizationService.canViewPaymentDetails(orderId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            OrderResponse order = orderServiceClient.getOrderById(orderId);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            System.err.println("Feign client error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
    }

    // Test endpoint to debug Feign client
    @GetMapping("/test-feign/{orderId}")
    public ResponseEntity<String> testFeignClient(@PathVariable("orderId") Integer orderId) {
        try {
            System.out.println("Testing Feign client for order ID: " + orderId);
            OrderResponse order = orderServiceClient.getOrderById(orderId);
            System.out.println("Feign client success: " + order);
            return ResponseEntity.ok("Feign client working! Order: " + order.getOrderStatus());
        } catch (Exception e) {
            System.err.println("Feign client test failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Feign client error: " + e.getMessage());
        }
    }
}
