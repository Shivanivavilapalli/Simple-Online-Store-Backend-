package com.example.onlinestore.service;

import com.example.onlinestore.dto.OrderItemRequest;
import com.example.onlinestore.dto.OrderRequest;
import com.example.onlinestore.dto.OrderResponse;
import com.example.onlinestore.entity.Customer;
import com.example.onlinestore.entity.Order;
import com.example.onlinestore.entity.OrderItem;
import com.example.onlinestore.entity.OrderStatus;
import com.example.onlinestore.entity.Product;
import com.example.onlinestore.exception.CustomerNotFoundException;
import com.example.onlinestore.exception.InsufficientStockException;
import com.example.onlinestore.repository.CustomerRepository;
import com.example.onlinestore.repository.OrderRepository;
import com.example.onlinestore.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Customer testCustomer;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer(1L, "John Doe", "john.doe@example.com", LocalDateTime.now());
        testProduct = new Product(101L, "Laptop", new BigDecimal("999.99"), 10, LocalDateTime.now());
    }

    @Test
    void testCreateOrder_Success() {
        // Arrange
        OrderRequest request = new OrderRequest(1L, Collections.singletonList(new OrderItemRequest(101L, 2)));

        when(customerRepository.existsById(1L)).thenReturn(true);
        when(productRepository.findById(101L)).thenReturn(Optional.of(testProduct));
        
        // Mock save logic to return the order with an ID and timestamp
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(500L);
            order.setCreatedDate(LocalDateTime.now());
            return order;
        });

        // Act
        OrderResponse response = orderService.createOrder(request);

        // Assert
        assertNotNull(response);
        assertEquals(500L, response.id());
        assertEquals(1L, response.customerId());
        assertEquals(new BigDecimal("1999.98"), response.totalAmount());
        assertEquals("CREATED", response.status());
        assertEquals(1, response.items().size());
        assertEquals(101L, response.items().get(0).productId());
        assertEquals(2, response.items().get(0).quantity());

        // Verify stock was deducted: 10 - 2 = 8
        assertEquals(8, testProduct.getStockQuantity());
        verify(productRepository, times(1)).save(testProduct);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testCreateOrder_InsufficientStock() {
        // Arrange
        // Try ordering 15 items when only 10 are in stock
        OrderRequest request = new OrderRequest(1L, Collections.singletonList(new OrderItemRequest(101L, 15)));

        when(customerRepository.existsById(1L)).thenReturn(true);
        when(productRepository.findById(101L)).thenReturn(Optional.of(testProduct));

        // Act & Assert
        InsufficientStockException exception = assertThrows(InsufficientStockException.class, () -> {
            orderService.createOrder(request);
        });

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        
        // Verify stock was NOT deducted
        assertEquals(10, testProduct.getStockQuantity());
        verify(productRepository, never()).save(any(Product.class));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void testCancelOrder_Success() {
        // Arrange
        Order existingOrder = new Order();
        existingOrder.setId(500L);
        existingOrder.setCustomerId(1L);
        existingOrder.setStatus(OrderStatus.CREATED);
        existingOrder.setTotalAmount(new BigDecimal("1999.98"));
        
        OrderItem item = new OrderItem();
        item.setId(201L);
        item.setProductId(101L);
        item.setQuantity(2);
        existingOrder.addOrderItem(item);

        when(orderRepository.findById(500L)).thenReturn(Optional.of(existingOrder));
        when(productRepository.findById(101L)).thenReturn(Optional.of(testProduct));
        
        // Mock save logic to return the updated order
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        OrderResponse response = orderService.cancelOrder(500L);

        // Assert
        assertNotNull(response);
        assertEquals("CANCELLED", response.status());

        // Verify stock was restored: 10 + 2 = 12
        assertEquals(12, testProduct.getStockQuantity());
        verify(productRepository, times(1)).save(testProduct);
        
        // Verify order status updated in repository
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository, times(1)).save(orderCaptor.capture());
        assertEquals(OrderStatus.CANCELLED, orderCaptor.getValue().getStatus());
    }
}
