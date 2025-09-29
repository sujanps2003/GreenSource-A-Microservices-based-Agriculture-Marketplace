package com.vilt.tapti.controller;

import com.vilt.tapti.dto.OrderRequest;
import com.vilt.tapti.dto.OrderResponse;
import com.vilt.tapti.dto.OrderStatusUpdateRequest;
import com.vilt.tapti.dto.UpdateOrderItemRequest;
import com.vilt.tapti.exceptions.OrderNotFoundException;
import com.vilt.tapti.model.Order;
import com.vilt.tapti.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<String> placeOrder(@RequestBody OrderRequest orderRequest) {
        Long loggedInUserId = getLoggedInUserId(); // from JWT

        // set userId inside orderRequest before sending to service
        orderRequest.setUserId(loggedInUserId.intValue());

        String orderMessage = orderService.placeOrder(orderRequest);
        return new ResponseEntity<>(orderMessage, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders() {
        List<Order> orders = orderService.getAllOrders();
        List<OrderResponse> orderResponses = orders.stream()
                .map(this::convertToOrderResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(orderResponses);
    }


    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable("id") Integer id) {
        Order order = orderService.getOrderById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));
        OrderResponse orderResponse = convertToOrderResponse(order);
        return ResponseEntity.ok(orderResponse);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByUserId(@PathVariable("userId") Integer userId) {
        List<Order> orders = orderService.getOrdersByUserId(userId);
        List<OrderResponse> orderResponses = orders.stream()
                .map(this::convertToOrderResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(orderResponses);
    }

    @PutMapping("/{id}/items")
    public ResponseEntity<OrderResponse> updateOrderItems(@PathVariable("id") Integer id, @RequestBody List<UpdateOrderItemRequest> updateRequests) {
        Order updatedOrder = orderService.updateOrderItems(id, updateRequests);
        OrderResponse orderResponse = convertToOrderResponse(updatedOrder);
        return ResponseEntity.ok(orderResponse);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable("id") Integer id) {
        Order cancelledOrder = orderService.cancelOrder(id);
        OrderResponse orderResponse = convertToOrderResponse(cancelledOrder);
        return ResponseEntity.ok(orderResponse);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable("id") Integer id, @RequestBody OrderStatusUpdateRequest statusRequest) {
        Order updatedOrder = orderService.updateOrderStatus(id, statusRequest.getNewStatus());
        OrderResponse orderResponse = convertToOrderResponse(updatedOrder);
        return ResponseEntity.ok(orderResponse);
    }
    
    private Long getLoggedInUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() != null) {
            return Long.valueOf(auth.getPrincipal().toString());
        }
        throw new RuntimeException("User not authenticated");
    }

    private OrderResponse convertToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        response.setUserId(order.getUserId());
        response.setOrderDate(order.getOrderDate());
        response.setOrderStatus(order.getOrderStatus());
        response.setTotalPrice(order.getTotalPrice());
        
        if (order.getOrderItems() != null) {
            List<OrderResponse.OrderItemResponse> itemResponses = order.getOrderItems().stream()
                    .map(this::convertToOrderItemResponse)
                    .collect(Collectors.toList());
            response.setOrderItems(itemResponses);
        }
        
        return response;
    }
    
    private OrderResponse.OrderItemResponse convertToOrderItemResponse(com.vilt.tapti.model.OrderItem orderItem) {
        OrderResponse.OrderItemResponse itemResponse = new OrderResponse.OrderItemResponse();
        itemResponse.setId(orderItem.getOrderItemId());
        itemResponse.setProductId(orderItem.getProductId().longValue());
        itemResponse.setQuantity(orderItem.getQuantity());
        itemResponse.setUnitPrice(orderItem.getPrice());
        itemResponse.setTotalPrice(orderItem.getPrice().multiply(java.math.BigDecimal.valueOf(orderItem.getQuantity())));
        return itemResponse;
    }

}

