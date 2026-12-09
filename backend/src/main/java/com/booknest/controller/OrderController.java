package com.booknest.controller;

import com.booknest.dto.response.OrderDTO;
import com.booknest.security.CustomUserDetails;
import com.booknest.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderDTO> checkout(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(principal.getId()));
    }

    @GetMapping
    public List<OrderDTO> getOrders(@AuthenticationPrincipal CustomUserDetails principal) {
        return orderService.getOrders(principal.getId());
    }

    @GetMapping("/{id}")
    public OrderDTO getOrder(@AuthenticationPrincipal CustomUserDetails principal, @PathVariable Long id) {
        return orderService.getOrder(principal.getId(), id);
    }
}
