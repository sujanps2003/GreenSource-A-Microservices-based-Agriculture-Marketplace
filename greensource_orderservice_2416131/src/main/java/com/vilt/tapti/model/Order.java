package com.vilt.tapti.model;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders") // Explicitly mapping to the 'orders' table
@Data // Lombok annotation to generate getters, setters, toString, etc.
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer orderId;

    @Column(nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    @Column(nullable = false)
    private String orderStatus;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    // This defines the one-to-many relationship.
    // An Order can have many OrderItems.
    @OneToMany(
        mappedBy = "order", // 'order' is the field in the OrderItem entity that maps back to this class
        cascade = CascadeType.ALL, // Operations (save, update, delete) on Order will cascade to its items
        orphanRemoval = true // If an item is removed from this list, it's deleted from the DB
    )
    private List<OrderItem> orderItems = new ArrayList<>();

    // Helper method to synchronize both sides of the relationship
    public void setOrderItems(List<OrderItem> orderItems) {
        if (orderItems != null) {
            this.orderItems.clear();
            this.orderItems.addAll(orderItems);
            orderItems.forEach(item -> item.setOrder(this));
        }
    }
}

