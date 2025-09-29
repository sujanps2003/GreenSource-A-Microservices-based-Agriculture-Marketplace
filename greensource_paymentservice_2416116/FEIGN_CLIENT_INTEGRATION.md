# Feign Client Integration - Payment Service to Order Service

This document explains how the Payment Service communicates with the Order Service using Spring Cloud OpenFeign.

## Overview

The Payment Service now uses Feign client to communicate with the Order Service for:
- Validating orders before processing payments
- Updating order status after successful payments
- Updating order status after refunds
- Retrieving order details

## Implementation Details

### 1. Dependencies Added

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

### 2. Configuration

#### Main Application Class
```java
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients  // Added this annotation
public class PaymentServiceMainApp {
    // ...
}
```

#### Application.yml Configuration
```yaml
feign:
  client:
    config:
      default:
        connect-timeout: 5000
        read-timeout: 10000
        logger-level: basic
  hystrix:
    enabled: false

logging:
  level:
    com.vilt.tapti.client: DEBUG
```

### 3. Feign Client Interface

**OrderServiceClient.java**
```java
@FeignClient(name = "order-service", url = "http://localhost:8083/api/orders")
public interface OrderServiceClient {
    @GetMapping("/{id}")
    OrderResponse getOrderById(@PathVariable("id") Integer id);

    @PutMapping("/{id}/status")
    OrderResponse updateOrderStatus(@PathVariable("id") Integer id, 
                                   @RequestBody OrderStatusUpdateRequest statusRequest);

    @GetMapping("/user/{userId}")
    ResponseEntity<OrderResponse[]> getOrdersByUserId(@PathVariable("userId") Integer userId);
}
```

### 4. DTOs Created

**OrderResponse.java** - Response DTO for order data
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Integer id;
    private Integer userId;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime orderDate;
    private LocalDateTime updatedAt;
    private List<OrderItemResponse> orderItems;
    
    // Inner class for order items
    public static class OrderItemResponse {
        // ... order item fields
    }
}
```

### 5. Service Integration

The `PaymentServiceImpl` now includes:

#### Order Validation
```java
private OrderResponse validateAndGetOrder(Integer orderId) {
    try {
        OrderResponse order = orderServiceClient.getOrderById(orderId);
        
        if (order == null) {
            throw new InvalidPaymentRequestException("Order not found with ID: " + orderId);
        }

        // Check if order is in a valid state for payment
        if (!"PENDING".equals(order.getStatus()) && !"CONFIRMED".equals(order.getStatus())) {
            throw new InvalidPaymentRequestException("Order is not in a valid state for payment. Current status: " + order.getStatus());
        }

        return order;
    } catch (Exception e) {
        throw new InvalidPaymentRequestException("Failed to validate order: " + e.getMessage());
    }
}
```

#### Order Status Updates
```java
private void updateOrderStatus(Integer orderId, String newStatus) {
    try {
        OrderServiceClient.OrderStatusUpdateRequest statusRequest = 
            new OrderServiceClient.OrderStatusUpdateRequest(newStatus);
        orderServiceClient.updateOrderStatus(orderId, statusRequest);
    } catch (Exception e) {
        // Log the error but don't fail the payment processing
        System.err.println("Failed to update order status: " + e.getMessage());
    }
}
```

### 6. API Endpoints

#### New Endpoint for Testing Feign Communication
```
GET /api/payments/order-details/{orderId}
```
This endpoint demonstrates how to use the Feign client to retrieve order details.

### 7. Workflow

1. **Payment Processing**:
   - Validate order exists and is in valid state
   - Process payment
   - Update order status to "PAID" if successful

2. **Refund Processing**:
   - Validate payment can be refunded
   - Process refund
   - Update order status to "REFUNDED"

### 8. Error Handling

- Order validation failures prevent payment processing
- Order status update failures are logged but don't fail payment processing
- Feign client exceptions are caught and converted to appropriate business exceptions

### 9. Testing

To test the integration:

1. Start both services (Order Service on port 8083, Payment Service on port 8085)
2. Create an order using the Order Service
3. Process a payment for that order using the Payment Service
4. Verify the order status is updated to "PAID"
5. Test refund functionality to verify order status updates to "REFUNDED"

### 10. Future Enhancements

- Add circuit breaker pattern using Hystrix or Resilience4j
- Implement retry mechanism for failed calls
- Add metrics and monitoring for Feign client calls
- Use service discovery instead of hardcoded URLs
