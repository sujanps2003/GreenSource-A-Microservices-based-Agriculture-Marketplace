package com.vilt.tapti.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.vilt.tapti.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findByFarmerId(Long farmerId);
}
