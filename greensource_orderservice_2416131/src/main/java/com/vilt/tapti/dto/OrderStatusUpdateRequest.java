package com.vilt.tapti.dto;

import lombok.Data;

@Data
public class OrderStatusUpdateRequest {

    private String newStatus;

    public String getNewStatus() {
        return this.newStatus;
    }
   
}

