package com.example.demo.controller;

import com.example.demo.dto.CartResponse;
import com.example.demo.dto.CreateCartItemRequest;
import com.example.demo.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/carts/{cartId}/items")
    public CartResponse addItem(@PathVariable Long cartId,
                                @Validated @RequestBody CreateCartItemRequest request) {
        return cartService.addItem(cartId, request);
    }

    @PutMapping("/carts/{cartId}/items/{itemId}")
    public CartResponse updateItem(@PathVariable Long cartId,
                                   @PathVariable Long itemId,
                                   @RequestBody CreateCartItemRequest request) {
        return cartService.updateItem(cartId, itemId, request.getQuantity());
    }

    @DeleteMapping("/carts/{cartId}/items/{itemId}")
    public void deleteItem(@PathVariable Long cartId,
                           @PathVariable Long itemId) {
        cartService.deleteItem(cartId, itemId);
    }

    @GetMapping("/carts/{cartId}")
    public CartResponse getCart(@PathVariable Long cartId) {
        return cartService.getCart(cartId);
    }
}
