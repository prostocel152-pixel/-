package com.example.demo.service;

import com.example.demo.dto.OrderResponse;
import com.example.demo.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse checkout(Long cartId);

    OrderResponse getById(Long id);

    List<OrderResponse> getAll();

    OrderResponse updateStatus(Long id, OrderStatus status);
}
