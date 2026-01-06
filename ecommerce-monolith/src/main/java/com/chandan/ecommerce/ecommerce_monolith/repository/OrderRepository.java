package com.chandan.ecommerce.ecommerce_monolith.repository;

import com.chandan.ecommerce.ecommerce_monolith.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
}
