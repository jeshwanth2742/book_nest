package com.booknest.controller;

import com.booknest.dto.request.BookRequest;
import com.booknest.dto.response.BookDTO;
import com.booknest.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * Unified listing/search/filter endpoint.
     * Examples:
     *   GET /api/books?page=0&size=12&sort=rating,desc
     *   GET /api/books?query=java
     *   GET /api/books?category=Programming&maxPrice=500
     */
    @GetMapping
    public ResponseEntity<Page<BookDTO>> list(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String difficulty,
            @PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(bookService.search(query, category, minPrice, maxPrice, difficulty, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<BookDTO>> search(
            @RequestParam String query,
            @PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(bookService.search(query, null, null, null, null, pageable));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<Page<BookDTO>> byCategory(
            @PathVariable String category,
            @PageableDefault(size = 12) Pageable pageable) {
        return ResponseEntity.ok(bookService.findByCategory(category, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getById(id));
    }

    @PostMapping
    public ResponseEntity<BookDTO> create(@Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
