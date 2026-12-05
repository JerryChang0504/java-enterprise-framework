package com.juitlearn.example.unit04.repository;

import com.juitlearn.example.unit04.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
