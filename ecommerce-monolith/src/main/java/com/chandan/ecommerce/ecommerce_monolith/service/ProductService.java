package com.chandan.ecommerce.ecommerce_monolith.service;

import com.chandan.ecommerce.ecommerce_monolith.dto.ProductDto;
import com.chandan.ecommerce.ecommerce_monolith.entity.Product;
import com.chandan.ecommerce.ecommerce_monolith.exception.ResourceNotFoundException;
import com.chandan.ecommerce.ecommerce_monolith.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Cacheable(value = "products",key = "'all'")
    public List<ProductDto> getAllProducts() {
        logger.debug("cache miss : fetching products from DB");
        return productRepository.findAll().stream()
                .map(this::toDto)  // Lambda mapping
                .toList();
    }

    @CacheEvict(value = "products",allEntries = true)
    public ProductDto createProduct(ProductDto dto) {
        Product entity = toEntity(dto);
        Product saved = productRepository.save(entity);
        return toDto(saved);
    }

    public Product getProductEntityById(Long id) {
        logger.debug("Fetching product entity by ID for internal use: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    @Cacheable(value = "products", key = "#id")  // Cache single product by ID (evict on update/create)
    public ProductDto getProductById(Long id) {
        logger.debug("Fetching product by ID: {}", id);
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));  // Custom exception
        return toDto(entity);
    }

    public List<ProductDto> getProductsWithOrderCounts(){
        return productRepository.findAll().stream()
                .map(product -> {
                    long orderCount = product.getOrderItems().size();
                    return toDto(product);
                })
                .collect(Collectors.toList());
    }

    private ProductDto toDto(Product entity) {
        return new ProductDto(entity.getId(), entity.getName(), entity.getDescription(),
                entity.getPrice(), entity.getStockQuantity(), ProductDto.Category.valueOf(entity.getCategory().name()));
    }

    private Product toEntity(ProductDto dto) {
        if (dto == null) {
            return null;
        }
        return Product.builder()  // Lombok builder
                .name(dto.name())
                .description(dto.description())
                .price(dto.price())
                .stockQuantity(dto.stockQuantity())
                .category(Product.Category.valueOf(dto.category().name()))
                .isActive(true)  // Explicit default
                .build();  // JPA will set ID/timestamps
    }

}
