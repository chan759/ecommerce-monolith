package com.chandan.ecommerce.ecommerce_monolith.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderItemDto(
        Long id,
        Integer quantity,
        BigDecimal price,  // Snapshot price
        ProductDto product
) {
}
