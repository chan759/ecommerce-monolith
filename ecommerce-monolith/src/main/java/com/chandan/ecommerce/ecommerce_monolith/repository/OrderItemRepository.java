package com.chandan.ecommerce.ecommerce_monolith.repository;

import com.chandan.ecommerce.ecommerce_monolith.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem,Long> {

}
