package com.booknest.service;

import com.booknest.dto.response.BookMapper;
import com.booknest.dto.response.WishlistItemDTO;
import com.booknest.entity.ActivityType;
import com.booknest.entity.Book;
import com.booknest.entity.User;
import com.booknest.entity.Wishlist;
import com.booknest.exception.DuplicateResourceException;
import com.booknest.repository.UserRepository;
import com.booknest.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final BookService bookService;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public List<WishlistItemDTO> getWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId).stream()
                .map(w -> WishlistItemDTO.builder()
                        .id(w.getId())
                        .book(BookMapper.toDto(w.getBook()))
                        .addedAt(w.getCreatedAt())
                        .build())
                .toList();
    }

    @Transactional
    public List<WishlistItemDTO> add(Long userId, Long bookId) {
        if (wishlistRepository.existsByUserIdAndBookId(userId, bookId)) {
            throw new DuplicateResourceException("Book is already in your wishlist");
        }
        Book book = bookService.findEntity(bookId);
        User user = userRepository.getReferenceById(userId);

        Wishlist wishlist = Wishlist.builder().user(user).book(book).build();
        wishlistRepository.save(wishlist);
        activityService.record(userId, book, ActivityType.WISHLISTED);

        return getWishlist(userId);
    }

    @Transactional
    public List<WishlistItemDTO> remove(Long userId, Long bookId) {
        wishlistRepository.deleteByUserIdAndBookId(userId, bookId);
        return getWishlist(userId);
    }
}
