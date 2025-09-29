package com.vilt.tapti.dto;

import lombok.Data;

@Data
public class OrderItemRequest {
    private Integer productId;
    private Integer quantity;
//    private java.math.BigDecimal price;
}
