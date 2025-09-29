
package com.vilt.tapti.client;

import com.vilt.tapti.dto.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;



@FeignClient(name = "product-service", url = "http://localhost:8082/api/products")
public interface ProductServiceClient {

    @GetMapping("/{id}")
    ProductResponse getProductById(@PathVariable("id") Long id);

    
    @PutMapping("/{id}/reduce-stock")
    ProductResponse reduceStock(@PathVariable("id") Long id,
                                @RequestParam("quantity") int quantity);
}

