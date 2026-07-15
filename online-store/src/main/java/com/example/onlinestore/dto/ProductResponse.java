package com.example.onlinestore.dto;

import com.example.onlinestore.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
    Long id,
    String name,
    BigDecimal price,
    Integer stockQuantity,
    LocalDateTime createdDate
) {
    public static ProductResponse fromEntity(Product product) {
        if (product == null) return null;
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getStockQuantity(),
            product.getCreatedDate()
        );
    }
}
