package com.booknest.service;

import com.booknest.dto.response.OrderDTO;
import com.booknest.entity.*;
import com.booknest.exception.BadRequestException;
import com.booknest.exception.ResourceNotFoundException;
import com.booknest.repository.CartItemRepository;
import com.booknest.repository.OrderRepository;
import com.booknest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ActivityService activityService;

    /** Checkout is a simulation only - no real payment integration. */
    @Transactional
    public OrderDTO checkout(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Your cart is empty - add some books before checking out");
        }

        User user = userRepository.getReferenceById(userId);

        BigDecimal total = cartItems.stream()
                .map(ci -> ci.getBook().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .user(user)
                .totalAmount(total)
                .status(OrderStatus.PLACED)
                .build();

        for (CartItem ci : cartItems) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .book(ci.getBook())
                    .quantity(ci.getQuantity())
                    .price(ci.getBook().getPrice())
                    .build();
            order.getItems().add(orderItem);
        }

        Order saved = orderRepository.save(order);

        for (CartItem ci : cartItems) {
            activityService.record(userId, ci.getBook(), ActivityType.PURCHASED);
        }

        cartItemRepository.deleteByUserId(userId);

        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return toDto(order);
    }

    private OrderDTO toDto(Order order) {
        List<OrderDTO.OrderItemDTO> items = order.getItems().stream()
                .map(oi -> OrderDTO.OrderItemDTO.builder()
                        .bookId(oi.getBook().getId())
                        .title(oi.getBook().getTitle())
                        .coverImage(oi.getBook().getCoverImage())
                        .quantity(oi.getQuantity())
                        .price(oi.getPrice())
                        .build())
                .toList();

        return OrderDTO.builder()
                .id(order.getId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}
