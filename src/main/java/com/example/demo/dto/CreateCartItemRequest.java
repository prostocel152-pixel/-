package com.example.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCartItemRequest {

    private Long cartId;
    private Long productId;
    private Integer quantity;
}
