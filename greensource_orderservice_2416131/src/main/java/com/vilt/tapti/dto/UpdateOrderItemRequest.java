package com.vilt.tapti.dto;

import lombok.Data;


@Data
public class UpdateOrderItemRequest {

    private Integer orderItemId;

    private Integer newQuantity;
}

