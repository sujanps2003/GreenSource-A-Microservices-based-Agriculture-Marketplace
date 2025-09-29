package com.vilt.tapti.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse { 
    private Integer orderId;
    private Integer userId;
    private LocalDateTime orderDate;
    private String orderStatus;  // Changed from OrderStatus enum to String to match Order entity
    private BigDecimal totalPrice;
    private List<OrderItemResponse> orderItems; 
    
    @Data
    public static class OrderItemResponse {
        private Integer id;
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }
}