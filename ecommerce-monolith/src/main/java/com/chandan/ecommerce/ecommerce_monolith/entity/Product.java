package com.chandan.ecommerce.ecommerce_monolith.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;


@Entity
@Table(name = "products",indexes = {@Index(name="idx_name",columnList = "name"),
                        @Index(name="idx_category",columnList = "category")})
@SQLDelete(sql = "UPDATE products set is_active = false,updated_at = CURRENT_TIMESTAMP where id = ? ")
@Where(clause = "is_active = true")
@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",updatable = false, nullable = false)
    private Long id;

    @NotBlank(message = "Name can not be null")
    @Size(min = 2,max = 100,message = "Name must be between 2-100 chars")
    private String name;

    @NotBlank(message = "Description is required")
    @Size(max = 1000)
    @Lob  // Large Object: For long text (CLOB in DB)
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")  // Custom column type
    private String description;


    @Positive(message = "Price must be positive")
    @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
    @Column(name = "price", precision = 10, scale = 2, nullable = false)  // Precision for BigDecimal
    private BigDecimal price;

    @PositiveOrZero(message = "Stock cannot be negative")
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    @Enumerated(EnumType.STRING)  // Stores as string (e.g., 'ELECTRONICS'), not ordinal (fragile)
    @Column(name = "category", nullable = false, length = 50)
    private Category category;

    @CreationTimestamp  // Auto-sets on insert (Hibernate-specific)
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp  // Auto-updates on changes
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;  // Default active


    // New: One-to-many with Orders (orders reference products)
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new java.util.ArrayList<>();  // Lazy load for perf

    public void addOrderItem(OrderItem item) { orderItems.add(item); }
    public void removeOrderItem(OrderItem item) { orderItems.remove(item); }


    public enum Category {
        ELECTRONICS, BOOKS, CLOTHING
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price + ", category=" + category + ", active=" + isActive + '}';
    }



}
