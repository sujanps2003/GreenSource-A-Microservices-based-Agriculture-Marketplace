package com.vilt.tapti.service;

import com.vilt.tapti.client.OrderServiceClient;
import com.vilt.tapti.dto.OrderResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class PaymentAuthorizationService {

    @Autowired
    private OrderServiceClient orderServiceClient;

    /**
     * Get the currently authenticated user ID from JWT token
     */
    public Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Long) {
            return (Long) auth.getPrincipal();
        }
        throw new RuntimeException("User not authenticated");
    }

    /**
     * Get the currently authenticated user's role
     */
    public String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities() != null && !auth.getAuthorities().isEmpty()) {
            String authority = auth.getAuthorities().iterator().next().getAuthority();
            // Remove "ROLE_" prefix to get the actual role
            return authority.startsWith("ROLE_") ? authority.substring(5) : authority;
        }
        throw new RuntimeException("User role not found");
    }

    /**
     * Check if the current user is an admin
     */
    public boolean isAdmin() {
        try {
            return "ADMIN".equals(getCurrentUserRole());
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * Check if the current user owns the specified order
     */
    public boolean userOwnsOrder(Integer orderId) {
        try {
            OrderResponse order = orderServiceClient.getOrderById(orderId);
            Long currentUserId = getCurrentUserId();
            return order != null && currentUserId.equals(order.getUserId());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if the current user can view payment details for the specified order
     */
    public boolean canViewPaymentDetails(Integer orderId) {
        return isAdmin() || userOwnsOrder(orderId);
    }

    /**
     * Check if the current user can modify payment status
     */
    public boolean canModifyPaymentStatus() {
        return isAdmin();
    }
}
