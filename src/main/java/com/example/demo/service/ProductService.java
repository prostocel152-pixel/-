package com.example.demo.service;

import com.example.demo.dto.CreateProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.dto.UpdateProductRequest;
import com.example.demo.entity.Product;
import org.springframework.data.domain.Page;

public interface ProductService {

    ProductResponse create(CreateProductRequest request);

    Page<ProductResponse> getProducts(Long categoryId, int page, int size);

    ProductResponse getById(Long id);

    ProductResponse update(Long id, UpdateProductRequest request);

    void delete(Long id);

    Product getProductEntity(Long id);

    void decreaseStock(Product product, int quantity);
}
