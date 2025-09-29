package com.vilt.tapti.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private Integer userId;
    private List<OrderItemRequest> orderItems;
}
