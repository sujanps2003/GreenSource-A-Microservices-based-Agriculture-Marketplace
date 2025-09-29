package com.vilt.tapti.service;

import com.vilt.tapti.dto.OrderRequest;
import com.vilt.tapti.dto.UpdateOrderItemRequest;
import com.vilt.tapti.dto.OrderItemRequest;
import com.vilt.tapti.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    String placeOrder(OrderRequest orderRequest);
    Optional<Order> getOrderById(Integer orderId);
    List<Order> getOrdersByUserId(Integer userId);
    Order updateOrderItems(Integer orderId, List<UpdateOrderItemRequest> updateRequests);
    Order cancelOrder(Integer orderId);
    Order updateOrderStatus(Integer orderId, String newStatus);
	List<Order> getAllOrders();
}

