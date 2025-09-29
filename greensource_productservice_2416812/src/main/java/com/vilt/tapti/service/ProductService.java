package com.vilt.tapti.service;

import java.util.List;
import java.util.Optional;

import com.vilt.tapti.dto.ProductDTO;
import com.vilt.tapti.model.Product;

public interface ProductService {
    Product createProduct(ProductDTO productDTO);
    List<Product> getAllProducts();
    Optional<Product> getProductById(Long id);
    List<Product> getProductsByFarmerId(Long farmerId);
    Product updateProduct(Long id, ProductDTO updatedProductDTO);
    void deleteProduct(Long id);
    Product updateStockWithoutAuth(Product product, int quantity);


}