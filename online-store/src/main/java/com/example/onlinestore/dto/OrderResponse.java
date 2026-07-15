package com.example.onlinestore.dto;

import com.example.onlinestore.entity.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public record OrderResponse(
    Long id,
    Long customerId,
    BigDecimal totalAmount,
    String status,
    LocalDateTime createdDate,
    List<OrderItemResponse> items
) {
    public static OrderResponse fromEntity(Order order) {
        if (order == null) return null;
        List<OrderItemResponse> itemResponses = order.getOrderItems() != null 
            ? order.getOrderItems().stream().map(OrderItemResponse::fromEntity).toList()
            : Collections.emptyList();
        return new OrderResponse(
            order.getId(),
            order.getCustomerId(),
            order.getTotalAmount(),
            order.getStatus().name(),
            order.getCreatedDate(),
            itemResponses
        );
    }
}
