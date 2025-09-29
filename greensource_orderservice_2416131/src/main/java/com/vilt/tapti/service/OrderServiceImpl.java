package com.vilt.tapti.service;

import com.vilt.tapti.client.ProductServiceClient;
import com.vilt.tapti.client.PaymentServiceClient;
import com.vilt.tapti.dto.OrderRequest;
import com.vilt.tapti.dto.ProductResponse;
import com.vilt.tapti.dto.UpdateOrderItemRequest;
import com.vilt.tapti.dto.PaymentRequest;
import com.vilt.tapti.dto.PaymentResponse;
import com.vilt.tapti.exceptions.InvalidOrderRequestException;
import com.vilt.tapti.exceptions.OrderNotFoundException;
import com.vilt.tapti.model.Order;
import com.vilt.tapti.model.OrderItem;
import com.vilt.tapti.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductServiceClient productServiceClient;
    @Autowired
    private PaymentServiceClient paymentServiceClient;

    @Override
    @Transactional
    public String placeOrder(OrderRequest orderRequest) {
        Order order = new Order();
        order.setUserId(orderRequest.getUserId());  // already injected from JWT
        order.setOrderDate(LocalDateTime.now());
        // Default status should be PENDING until payment is completed
        order.setOrderStatus("PENDING");

        List<OrderItem> orderItems = orderRequest.getOrderItems().stream()
                .map(itemDto -> {
                    ProductResponse product = productServiceClient.getProductById(itemDto.getProductId().longValue());

                    if (product == null) {
                        throw new InvalidOrderRequestException("Product not found with ID: " + itemDto.getProductId());
                    }

                    if (product.getStockQuantity() < itemDto.getQuantity()) {
                        throw new InvalidOrderRequestException("Not enough stock for product: " + product.getProductName());
                    }

                    OrderItem orderItem = new OrderItem();
                    orderItem.setProductId(itemDto.getProductId());
                    orderItem.setQuantity(itemDto.getQuantity());
                    orderItem.setPrice(BigDecimal.valueOf(product.getPrice()));
                    orderItem.setOrder(order);
                    return orderItem;
                }).collect(Collectors.toList());

        order.setOrderItems(orderItems);

        BigDecimal totalPrice = orderItems.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalPrice(totalPrice);

        Order savedOrder = orderRepository.save(order);

        // --- Reduce stock after order is saved ---
        orderItems.forEach(item -> {
            Long productId = item.getProductId().longValue();
            int quantity = item.getQuantity();
            productServiceClient.reduceStock(productId, quantity);
        });

        // Do not auto-create payment here; client must initiate payment separately

        return "Order successfully placed with order ID: " + savedOrder.getOrderId();
    }
    
    @Override
    public List<Order> getAllOrders(){
    	return orderRepository.findAll();
    }



    @Override
    public Optional<Order> getOrderById(Integer orderId) {
        return orderRepository.findById(orderId);
    }

    @Override
    public List<Order> getOrdersByUserId(Integer userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public Order updateOrderItems(Integer orderId, List<UpdateOrderItemRequest> updateRequests) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        if (!"PENDING".equals(order.getOrderStatus())) {
            throw new InvalidOrderRequestException("Cannot update items for an order that is already being processed. Status: " + order.getOrderStatus());
        }

        Map<Integer, OrderItem> orderItemMap = order.getOrderItems().stream()
                .collect(Collectors.toMap(OrderItem::getOrderItemId, item -> item));

        for (UpdateOrderItemRequest request : updateRequests) {
            OrderItem itemToUpdate = orderItemMap.get(request.getOrderItemId());
            if (itemToUpdate == null) {
                throw new OrderNotFoundException("OrderItem with ID " + request.getOrderItemId() + " not found in Order " + orderId);
            }
            itemToUpdate.setQuantity(request.getNewQuantity());
        }

        BigDecimal newTotalPrice = order.getOrderItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalPrice(newTotalPrice);

        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order cancelOrder(Integer orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        if (!"PENDING".equals(order.getOrderStatus())) {
            throw new InvalidOrderRequestException("Order cannot be cancelled as it is already being processed. Status: " + order.getOrderStatus());
        }
        
        order.setOrderStatus("CANCELLED");
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order updateOrderStatus(Integer orderId, String newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

        // Business logic: prevent updating status of a completed or cancelled order
        List<String> finalStates = Arrays.asList("DELIVERED", "CANCELLED");
        if(finalStates.contains(order.getOrderStatus())) {
            throw new InvalidOrderRequestException("Cannot update status of an order that is already " + order.getOrderStatus());
        }
        
        order.setOrderStatus(newStatus);
        return orderRepository.save(order);
    }
}

