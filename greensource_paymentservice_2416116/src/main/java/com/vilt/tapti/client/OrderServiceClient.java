package com.vilt.tapti.client;

import com.vilt.tapti.config.FeignConfig;
import com.vilt.tapti.dto.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ORDERSERVICE", configuration = FeignConfig.class)
public interface OrderServiceClient {

    @GetMapping("/api/orders/{id}")
    OrderResponse getOrderById(@PathVariable("id") Integer id);

    @PutMapping("/api/orders/{id}/status")
    OrderResponse updateOrderStatus(@PathVariable("id") Integer id, 
                                   @RequestBody OrderStatusUpdateRequest statusRequest);

    @GetMapping("/api/orders/user/{userId}")
    ResponseEntity<OrderResponse[]> getOrdersByUserId(@PathVariable("userId") Integer userId);

    // Inner class for status update request
    class OrderStatusUpdateRequest {
        private String newStatus;

        public OrderStatusUpdateRequest() {}

        public OrderStatusUpdateRequest(String newStatus) {
            this.newStatus = newStatus;
        }

        public String getNewStatus() {
            return newStatus;
        }

        public void setNewStatus(String newStatus) {
            this.newStatus = newStatus;
        }
    }
}
