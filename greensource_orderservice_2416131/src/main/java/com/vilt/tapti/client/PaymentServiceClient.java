package com.vilt.tapti.client;

import com.vilt.tapti.dto.PaymentRequest;
import com.vilt.tapti.dto.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "paymentservice", configuration = com.vilt.tapti.config.FeignAuthConfig.class)
public interface PaymentServiceClient {

    @PostMapping("/api/payments")
    PaymentResponse createPayment(@RequestBody PaymentRequest paymentRequest);

    @GetMapping("/api/payments/{id}")
    PaymentResponse getPaymentById(@PathVariable("id") Integer id);

    @GetMapping("/api/payments/order/{orderId}")
    ResponseEntity<PaymentResponse[]> getPaymentsByOrderId(@PathVariable("orderId") Integer orderId);
}
