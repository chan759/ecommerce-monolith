package com.chandan.ecommerce.ecommerce_monolith.service;

import com.chandan.ecommerce.ecommerce_monolith.dto.OrderDto;
import com.chandan.ecommerce.ecommerce_monolith.dto.OrderItemDto;
import com.chandan.ecommerce.ecommerce_monolith.dto.ProductDto;
import com.chandan.ecommerce.ecommerce_monolith.entity.Order;
import com.chandan.ecommerce.ecommerce_monolith.entity.OrderItem;
import com.chandan.ecommerce.ecommerce_monolith.entity.Product;
import com.chandan.ecommerce.ecommerce_monolith.repository.OrderItemRepository;
import com.chandan.ecommerce.ecommerce_monolith.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductService productService;

    public List<OrderDto> getAllOrders() {
        logger.debug("Fetching all orders with items");
        return orderRepository.findAll().stream()
                .map(this::toDto)  // Stream maps Orders to DTOs with nested items
                .collect(Collectors.toList());
    }

    public OrderDto createOrder(List<OrderItemDto> itemDtos) {  // Input: List of items
        logger.info("Creating order with {} items", itemDtos.size());

        Order order = Order.builder().build();  // New order
        List<OrderItem> items = itemDtos.stream()
                .map(this::toEntity)  // Stream to entities (lookup products)
                .peek(item -> item.setOrder(order))  // Set bidirectional
                .collect(Collectors.toList());

        order.getOrderItems().addAll(items);  // Cascade save
        Order savedOrder = orderRepository.save(order);  // Saves order + items (joins via FKs)

        return toDto(savedOrder);
    }
    // Private Mappings (Builders + Nested Streams)
    private OrderDto toDto(Order entity) {
        List<OrderItemDto> itemDtos = entity.getOrderItems().stream()  // Nested join mapping
                .map(this::toItemDto)
                .collect(Collectors.toList());
        return new OrderDto(
                entity.getId(),
                entity.getOrderDate(),
                entity.getTotalAmount(),
                itemDtos  // Nested: Each has ProductDto
        );
    }

    private OrderItemDto toItemDto(OrderItem entity) {
        return new OrderItemDto(
                entity.getId(),
                entity.getQuantity(),
                entity.getPrice(),
                new ProductDto(  // Nested ProductDto from join
                        entity.getProduct().getId(),
                        entity.getProduct().getName(),
                        entity.getProduct().getDescription(),
                        entity.getProduct().getPrice(),
                        entity.getProduct().getStockQuantity(),
                        ProductDto.Category.valueOf(entity.getProduct().getCategory().name())
                )
        );
    }

    private OrderItem toEntity(OrderItemDto dto) {
        // Lookup full Product (for FK)
        Product product = productService.getProductEntityById(dto.product().id());  // Assume getById method
        return OrderItem.builder()
                .product(product)  // Sets product_id FK
                .quantity(dto.quantity())
                .price(dto.price())
                .build();
    }

}
