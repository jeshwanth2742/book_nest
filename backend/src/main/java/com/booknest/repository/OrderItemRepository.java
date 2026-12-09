package com.booknest.repository;

import com.booknest.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderUserId(Long userId);
    List<OrderItem> findByOrderUserIdAndBookCategory(Long userId, String category);
}
