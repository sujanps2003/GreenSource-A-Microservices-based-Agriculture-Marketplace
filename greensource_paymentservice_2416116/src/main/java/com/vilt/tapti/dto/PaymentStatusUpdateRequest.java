package com.vilt.tapti.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentStatusUpdateRequest {

    @NotBlank(message = "New status is required")
    private String newStatus;

    // Getters and Setters
    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }
}
