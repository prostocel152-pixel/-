package com.example.demo.service;

import com.example.demo.dto.CartResponse;
import com.example.demo.dto.CreateCartItemRequest;
import com.example.demo.entity.CartItem;

import java.util.List;

public interface CartService {

    CartResponse addItem(Long cartId, CreateCartItemRequest request);

    CartResponse updateItem(Long cartId, Long itemId, Integer quantity);

    void deleteItem(Long cartId, Long itemId);

    CartResponse getCart(Long cartId);

    List<CartItem> getCartItems(Long cartId);

    void clearCart(Long cartId);
}
