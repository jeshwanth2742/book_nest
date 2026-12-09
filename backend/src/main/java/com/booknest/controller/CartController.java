package com.booknest.controller;

import com.booknest.dto.request.CartItemRequest;
import com.booknest.dto.response.CartItemDTO;
import com.booknest.security.CustomUserDetails;
import com.booknest.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public List<CartItemDTO> getCart(@AuthenticationPrincipal CustomUserDetails principal) {
        return cartService.getCart(principal.getId());
    }

    @PostMapping
    public List<CartItemDTO> addToCart(@AuthenticationPrincipal CustomUserDetails principal,
                                        @Valid @RequestBody CartItemRequest request) {
        return cartService.addOrUpdate(principal.getId(), request);
    }

    @PutMapping("/{bookId}")
    public List<CartItemDTO> updateQuantity(@AuthenticationPrincipal CustomUserDetails principal,
                                             @PathVariable Long bookId,
                                             @RequestBody Map<String, @Min(1) Integer> body) {
        Integer quantity = body.get("quantity");
        return cartService.updateQuantity(principal.getId(), bookId, quantity);
    }

    @DeleteMapping("/{bookId}")
    public List<CartItemDTO> remove(@AuthenticationPrincipal CustomUserDetails principal,
                                     @PathVariable Long bookId) {
        return cartService.remove(principal.getId(), bookId);
    }
}
