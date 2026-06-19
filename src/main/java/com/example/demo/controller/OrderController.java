package com.example.demo.controller;

import com.example.demo.dto.OrderResponse;
import com.example.demo.entity.OrderStatus;
import com.example.demo.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/carts/{cartId}/checkout")
    public OrderResponse checkout(@PathVariable Long cartId) {
        return orderService.checkout(cartId);
    }

    @GetMapping("/orders/{id}")
    public OrderResponse getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @GetMapping("/orders")
    public List<OrderResponse> getAll() {
        return orderService.getAll();
    }

    @PatchMapping("/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @RequestBody OrderStatus status) {
        return orderService.updateStatus(id, status);
    }
}
