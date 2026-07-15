package com.example.onlinestore.dto;

import com.example.onlinestore.entity.Customer;
import java.time.LocalDateTime;

public record CustomerResponse(
    Long id,
    String name,
    String email,
    LocalDateTime createdDate
) {
    public static CustomerResponse fromEntity(Customer customer) {
        if (customer == null) return null;
        return new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getCreatedDate()
        );
    }
}
