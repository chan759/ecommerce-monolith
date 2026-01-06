package com.chandan.ecommerce.ecommerce_monolith.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductDto(  // Java 17+ record: Immutable, concise (auto getters/equals)
                           Long id,
                           @NotBlank String name,
                           @NotBlank String description,
                           @Positive BigDecimal price,
                           @PositiveOrZero Integer stockQuantity,
                           ProductDto.Category category  // Nested enum
) {
    public enum Category {
        ELECTRONICS, BOOKS, CLOTHING
    }
}