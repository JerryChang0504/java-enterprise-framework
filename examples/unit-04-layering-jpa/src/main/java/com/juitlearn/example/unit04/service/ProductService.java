package com.juitlearn.example.unit04.service;

import com.juitlearn.example.unit04.entity.Product;
import com.juitlearn.example.unit04.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> listAll() {
        return productRepository.findAll();
    }

    public Product create(String name, Double price) {
        return productRepository.save(new Product(name, price));
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
