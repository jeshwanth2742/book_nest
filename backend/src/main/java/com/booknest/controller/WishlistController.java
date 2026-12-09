package com.booknest.controller;

import com.booknest.dto.response.WishlistItemDTO;
import com.booknest.security.CustomUserDetails;
import com.booknest.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public List<WishlistItemDTO> getWishlist(@AuthenticationPrincipal CustomUserDetails principal) {
        return wishlistService.getWishlist(principal.getId());
    }

    @PostMapping("/{bookId}")
    public List<WishlistItemDTO> add(@AuthenticationPrincipal CustomUserDetails principal,
                                      @PathVariable Long bookId) {
        return wishlistService.add(principal.getId(), bookId);
    }

    @DeleteMapping("/{bookId}")
    public List<WishlistItemDTO> remove(@AuthenticationPrincipal CustomUserDetails principal,
                                         @PathVariable Long bookId) {
        return wishlistService.remove(principal.getId(), bookId);
    }
}
