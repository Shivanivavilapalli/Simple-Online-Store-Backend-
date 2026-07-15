package com.example.onlinestore.service;

import com.example.onlinestore.dto.OrderItemRequest;
import com.example.onlinestore.dto.OrderRequest;
import com.example.onlinestore.dto.OrderResponse;
import com.example.onlinestore.entity.Order;
import com.example.onlinestore.entity.OrderItem;
import com.example.onlinestore.entity.OrderStatus;
import com.example.onlinestore.entity.Product;
import com.example.onlinestore.exception.CustomerNotFoundException;
import com.example.onlinestore.exception.InsufficientStockException;
import com.example.onlinestore.exception.ProductNotFoundException;
import com.example.onlinestore.repository.CustomerRepository;
import com.example.onlinestore.repository.OrderRepository;
import com.example.onlinestore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public OrderResponse createOrder(OrderRequest request) {
        // 1. Check if customer exists
        if (!customerRepository.existsById(request.customerId())) {
            throw new CustomerNotFoundException("Customer with ID " + request.customerId() + " not found");
        }

        Order order = new Order();
        order.setCustomerId(request.customerId());
        order.setStatus(OrderStatus.CREATED);
        
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Process order items
        for (OrderItemRequest itemReq : request.items()) {
            // 2. Check if product exists
            Product product = productRepository.findById(itemReq.productId())
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + itemReq.productId() + " not found"));

            // 3. Verify stock availability
            if (product.getStockQuantity() < itemReq.quantity()) {
                throw new InsufficientStockException("Insufficient stock for product '" + product.getName() 
                    + "'. Available: " + product.getStockQuantity() + ", Requested: " + itemReq.quantity());
            }

            // 4. Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.quantity());
            productRepository.save(product);

            // 5. Calculate total amount (product price * quantity)
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));
            totalAmount = totalAmount.add(itemTotal);

            // Create and link order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(itemReq.quantity());
            order.addOrderItem(orderItem);
        }

        order.setTotalAmount(totalAmount);

        // 6. Save order (persists order and all its cascaded order items)
        Order savedOrder = orderRepository.save(order);

        // 7. Return response
        return OrderResponse.fromEntity(savedOrder);
    }

    public OrderResponse cancelOrder(Long orderId) {
        // Fetch order
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order with ID " + orderId + " not found"));

        // Verify status is not already CANCELLED
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order with ID " + orderId + " is already CANCELLED");
        }

        // Restore stock
        for (OrderItem item : order.getOrderItems()) {
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + item.getProductId() 
                    + " not found during order cancellation. Cannot restore stock."));

            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        // Update status
        order.setStatus(OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);

        return OrderResponse.fromEntity(updatedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
            .map(OrderResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Order with ID " + id + " not found"));
        return OrderResponse.fromEntity(order);
    }
}
