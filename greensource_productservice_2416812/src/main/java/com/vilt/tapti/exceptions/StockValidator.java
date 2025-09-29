package com.vilt.tapti.exceptions;

import com.vilt.tapti.model.Product;

public class StockValidator {

    public static void validateStock(Product product, int quantity) {
        if (quantity <= 0) {
            throw new StockValidationException("Quantity must be greater than 0.");
        }

        if (product.getStockQuantity() <= 0) {
            throw new StockValidationException("Product is out of stock: " + product.getProductName());
        }

        if (product.getStockQuantity() < quantity) {
            throw new StockValidationException("Not enough stock for product: " + product.getProductName());
        }
    }
}
