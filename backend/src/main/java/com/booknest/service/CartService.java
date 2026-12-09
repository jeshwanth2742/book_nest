package com.booknest.service;

import com.booknest.dto.request.CartItemRequest;
import com.booknest.dto.response.BookMapper;
import com.booknest.dto.response.CartItemDTO;
import com.booknest.entity.ActivityType;
import com.booknest.entity.Book;
import com.booknest.entity.CartItem;
import com.booknest.entity.User;
import com.booknest.exception.ResourceNotFoundException;
import com.booknest.repository.CartItemRepository;
import com.booknest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BookService bookService;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public List<CartItemDTO> getCart(Long userId) {
        return cartItemRepository.findByUserId(userId).stream().map(this::toDto).toList();
    }

    @Transactional
    public List<CartItemDTO> addOrUpdate(Long userId, CartItemRequest request) {
        Book book = bookService.findEntity(request.getBookId());
        User user = userRepository.getReferenceById(userId);

        CartItem item = cartItemRepository.findByUserIdAndBookId(userId, request.getBookId())
                .orElseGet(() -> CartItem.builder().user(user).book(book).quantity(0).build());

        boolean isNew = item.getId() == null;
        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        if (isNew) {
            activityService.record(userId, book, ActivityType.ADDED_TO_CART);
        }

        return getCart(userId);
    }

    @Transactional
    public List<CartItemDTO> updateQuantity(Long userId, Long bookId, Integer quantity) {
        CartItem item = cartItemRepository.findByUserIdAndBookId(userId, bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book is not in your cart"));
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return getCart(userId);
    }

    @Transactional
    public List<CartItemDTO> remove(Long userId, Long bookId) {
        cartItemRepository.deleteByUserIdAndBookId(userId, bookId);
        return getCart(userId);
    }

    @Transactional
    public void clear(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private CartItemDTO toDto(CartItem item) {
        BigDecimal subtotal = item.getBook().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return CartItemDTO.builder()
                .id(item.getId())
                .book(BookMapper.toDto(item.getBook()))
                .quantity(item.getQuantity())
                .subtotal(subtotal)
                .build();
    }
}
