package com.vilt.tapti.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vilt.tapti.dto.ProductDTO;
import com.vilt.tapti.model.Product;
import com.vilt.tapti.exceptions.ProductNotFoundException;
import com.vilt.tapti.exceptions.StockValidator;
import com.vilt.tapti.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<String> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        Product savedProduct = productService.createProduct(productDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Product successfully added with ID: " + savedProduct.getProductId());
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + id + " not found."));
    }

    @GetMapping("/farmer/{userId}")
    public ResponseEntity<List<Product>> getProductsByFarmer(@PathVariable("userId") Long userId) {
        List<Product> products = productService.getProductsByFarmerId(userId);
        if (products.isEmpty()) {
            throw new ProductNotFoundException("No products found for farmer with ID " + userId);
        }
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable("id") Long id, 
                                                @Valid @RequestBody ProductDTO updatedProductDTO) {
        try {
            Product product = productService.updateProduct(id, updatedProductDTO);
            return ResponseEntity.ok("Product with ID " + product.getProductId() + " successfully updated.");
        } catch (ProductNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable("id") Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok("Product with ID " + id + " successfully deleted.");
        } catch (ProductNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }


    @PutMapping("/{id}/reduce-stock")
    public ResponseEntity<Product> reduceStock(@PathVariable Long id, @RequestParam int quantity) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + id + " not found."));

 
//        if (product.getStockQuantity() < quantity) {
//            throw new RuntimeException("Not enough stock for product: " + product.getProductName());
//        }
        StockValidator.validateStock(product, quantity);

        // reduce and save
        Product updated = productService.updateStockWithoutAuth(product, quantity);
        return ResponseEntity.ok(updated);
    }



}