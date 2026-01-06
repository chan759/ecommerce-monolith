package com.chandan.ecommerce.ecommerce_monolith.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(
        Long id,
        LocalDateTime orderDate,
        BigDecimal totalAmount,
        List<OrderItemDto> orderItems

) {
}
