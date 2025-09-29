package com.vilt.tapti.service;

import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.vilt.tapti.exceptions.ProductOwnershipException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vilt.tapti.dto.ProductDTO;
import com.vilt.tapti.model.Product;
import com.vilt.tapti.exceptions.ProductNotFoundException;
import com.vilt.tapti.repository.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public Product createProduct(ProductDTO productDTO) {
        Product product = mapToEntity(productDTO);
        return productRepository.save(product);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public List<Product> getProductsByFarmerId(Long farmerId) {
        return productRepository.findByFarmerId(farmerId);
    }

    @Override
    public Product updateProduct(Long id, ProductDTO updatedProductDTO) {
        return productRepository.findById(id).map(existingProduct -> {
            // Get logged-in farmer ID from JWT
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String loggedInFarmerId = auth.getName();

            if (!existingProduct.getFarmerId().toString().equals(loggedInFarmerId)) {
                throw new ProductOwnershipException("You are not authorized to update this product.");
            }

            existingProduct.setProductName(updatedProductDTO.getProductName());
            existingProduct.setDescription(updatedProductDTO.getDescription());
            existingProduct.setPrice(updatedProductDTO.getPrice());
            existingProduct.setUnit(updatedProductDTO.getUnit());
            existingProduct.setStockQuantity(updatedProductDTO.getStockQuantity());
            existingProduct.setExpiryDate(updatedProductDTO.getExpiryDate());
            existingProduct.setStatus(updatedProductDTO.getStatus());
            existingProduct.setCategoryName(updatedProductDTO.getCategoryName());

            return productRepository.save(existingProduct);
        }).orElseThrow(() -> new ProductNotFoundException("Product with ID " + id + " not found."));
    }


    private Product mapToEntity(ProductDTO dto) {
        Product product = new Product();
        product.setProductName(dto.getProductName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setUnit(dto.getUnit());
        product.setStockQuantity(dto.getStockQuantity());
        product.setExpiryDate(dto.getExpiryDate());
        product.setStatus(dto.getStatus());
        product.setCategoryName(dto.getCategoryName());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String farmerIdStr = auth.getName(); // "12"
        Long farmerId = Long.valueOf(farmerIdStr);

        product.setFarmerId(farmerId);


        return product;
    }


    

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + id + " not found."));

        // Get logged-in farmer ID from JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String loggedInFarmerId = auth.getName();

        if (!product.getFarmerId().toString().equals(loggedInFarmerId)) {
            throw new ProductOwnershipException("You are not authorized to delete this product.");
        }

        productRepository.delete(product);
    }
    
    @Override
    public Product updateStockWithoutAuth(Product product, int quantity) {
        product.setStockQuantity(product.getStockQuantity() - quantity);
        return productRepository.save(product);
    }


}