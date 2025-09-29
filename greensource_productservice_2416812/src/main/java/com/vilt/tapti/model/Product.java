package com.vilt.tapti.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    private String productName;

    private String description;

    private Double price;

    private String unit;

    private Integer stockQuantity;

    private LocalDate expiryDate;

    private String status;

    private Long farmerId;

    private String categoryName;
}
