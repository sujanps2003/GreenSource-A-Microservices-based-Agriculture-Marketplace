package com.vilt.tapti.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/fallback")
public class GatewayFallbackController {

    @GetMapping("/users")
    public Mono<ResponseEntity<String>> userFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("User Service is currently unavailable. Please try again later."));
    }

    @GetMapping("/products")
    public Mono<ResponseEntity<String>> productFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("Product Service is currently unavailable. Please try again later."));
    }

    @GetMapping("/orders")
    public Mono<ResponseEntity<String>> orderFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("Order Service is currently unavailable. Please try again later."));
    }

    @GetMapping("/payments")
    public Mono<ResponseEntity<String>> paymentFallback() {
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("Payment Service is currently unavailable. Please try again later."));
    }
}
