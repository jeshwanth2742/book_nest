package com.booknest.service;

import com.booknest.dto.request.BookRequest;
import com.booknest.dto.response.BookDTO;
import com.booknest.dto.response.BookMapper;
import com.booknest.entity.ActivityType;
import com.booknest.entity.Book;
import com.booknest.exception.ResourceNotFoundException;
import com.booknest.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final ActivityService activityService;

    @Transactional(readOnly = true)
    public Page<BookDTO> search(String query, String category, BigDecimal minPrice, BigDecimal maxPrice,
                                 String difficulty, Pageable pageable) {
        return bookRepository.search(blankToNull(query), blankToNull(category), minPrice, maxPrice,
                        blankToNull(difficulty), pageable)
                .map(BookMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<BookDTO> findByCategory(String category, Pageable pageable) {
        return bookRepository.findByCategoryIgnoreCase(category, pageable).map(BookMapper::toDto);
    }

    /** Fetches a book and, if the caller is authenticated, records a VIEWED activity. */
    @Transactional
    public BookDTO getById(Long id) {
        Book book = findEntity(id);
        activityService.currentUserIdIfAuthenticated()
                .ifPresent(userId -> activityService.record(userId, book, ActivityType.VIEWED));
        return BookMapper.toDto(book);
    }

    @Transactional(readOnly = true)
    public Book findEntity(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    @Transactional
    public BookDTO create(BookRequest request) {
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .category(request.getCategory())
                .tags(BookMapper.joinTags(request.getTags()))
                .description(request.getDescription())
                .price(request.getPrice())
                .rating(request.getRating() != null ? request.getRating() : 0.0)
                .difficultyLevel(request.getDifficultyLevel())
                .coverImage(request.getCoverImage())
                .build();
        return BookMapper.toDto(bookRepository.save(book));
    }

    @Transactional
    public BookDTO update(Long id, BookRequest request) {
        Book book = findEntity(id);
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setCategory(request.getCategory());
        book.setTags(BookMapper.joinTags(request.getTags()));
        book.setDescription(request.getDescription());
        book.setPrice(request.getPrice());
        if (request.getRating() != null) {
            book.setRating(request.getRating());
        }
        book.setDifficultyLevel(request.getDifficultyLevel());
        book.setCoverImage(request.getCoverImage());
        return BookMapper.toDto(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
