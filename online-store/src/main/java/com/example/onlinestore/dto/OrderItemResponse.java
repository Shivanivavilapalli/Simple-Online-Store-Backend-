package com.example.onlinestore.dto;

import com.example.onlinestore.entity.OrderItem;

public record OrderItemResponse(
    Long productId,
    Integer quantity
) {
    public static OrderItemResponse fromEntity(OrderItem item) {
        if (item == null) return null;
        return new OrderItemResponse(
            item.getProductId(),
            item.getQuantity()
        );
    }
}
