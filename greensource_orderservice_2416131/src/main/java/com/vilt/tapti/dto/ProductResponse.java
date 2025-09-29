package com.vilt.tapti.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductResponse {
    private Long productId;
    private String productName;
    private Double price;
    private Integer stockQuantity;
}