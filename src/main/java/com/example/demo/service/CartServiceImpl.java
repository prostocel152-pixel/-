package com.example.demo.service;

import com.example.demo.dto.CartItemResponse;
import com.example.demo.dto.CartResponse;
import com.example.demo.dto.CreateCartItemRequest;
import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CartItemRepository;
import com.example.demo.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    @Override
    @Transactional
    public CartResponse addItem(Long cartId, CreateCartItemRequest request) {
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new BadRequestException("Quantity must be positive");
        }

        Cart cart = getOrCreateCart(cartId);
        Product product = productService.getProductEntity(request.getProductId());

        if (request.getQuantity() > product.getStockQuantity()) {
            throw new BadRequestException("Insufficient stock for product: " + product.getName());
        }

        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cartId, product.getId())
                .orElseGet(() -> CartItem.builder()
                        .cart(cart)
                        .product(product)
                        .quantity(0)
                        .build());
        cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
        cartItemRepository.save(cartItem);

        return buildCartResponse(cartId);
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long cartId, Long itemId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BadRequestException("Quantity must be positive");
        }

        CartItem cartItem = cartItemRepository.findByIdAndCartId(itemId, cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        Product product = productService.getProductEntity(cartItem.getProduct().getId());
        if (quantity > product.getStockQuantity()) {
            throw new BadRequestException("Insufficient stock for product: " + product.getName());
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);
        return buildCartResponse(cartId);
    }

    @Override
    @Transactional
    public void deleteItem(Long cartId, Long itemId) {
        CartItem cartItem = cartItemRepository.findByIdAndCartId(itemId, cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        cartItemRepository.delete(cartItem);
    }

    @Override
    public CartResponse getCart(Long cartId) {
        if (!cartRepository.existsById(cartId)) {
            throw new ResourceNotFoundException("Cart not found with id=" + cartId);
        }
        return buildCartResponse(cartId);
    }

    @Override
    public List<CartItem> getCartItems(Long cartId) {
        return cartItemRepository.findByCartId(cartId);
    }

    @Override
    @Transactional
    public void clearCart(Long cartId) {
        cartItemRepository.deleteByCartId(cartId);
    }

    private Cart getOrCreateCart(Long cartId) {
        return cartRepository.findById(cartId)
                .orElseGet(() -> cartRepository.save(Cart.builder().id(cartId).build()));
    }

    private CartResponse buildCartResponse(Long cartId) {
        List<CartItem> items = cartItemRepository.findByCartId(cartId);
        List<CartItemResponse> itemResponses = items.stream()
                .map(this::toCartItemResponse)
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .id(cartId)
                .items(itemResponses)
                .totalPrice(total)
                .build();
    }

    private CartItemResponse toCartItemResponse(CartItem item) {
        return CartItemResponse.builder()
                .id(item.getId())
                .cartId(item.getCart().getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .build();
    }
}
