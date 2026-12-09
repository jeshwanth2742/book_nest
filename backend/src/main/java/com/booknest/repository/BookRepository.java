package com.booknest.repository;

import com.booknest.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    Page<Book> findByCategoryIgnoreCase(String category, Pageable pageable);

    @Query("""
           select b from Book b
           where (:query is null or lower(b.title) like lower(concat('%', :query, '%'))
                                   or lower(b.author) like lower(concat('%', :query, '%'))
                                   or lower(b.tags) like lower(concat('%', :query, '%')))
             and (:category is null or lower(b.category) = lower(:category))
             and (:minPrice is null or b.price >= :minPrice)
             and (:maxPrice is null or b.price <= :maxPrice)
             and (:difficulty is null or lower(b.difficultyLevel) = lower(:difficulty))
           """)
    Page<Book> search(@Param("query") String query,
                       @Param("category") String category,
                       @Param("minPrice") BigDecimal minPrice,
                       @Param("maxPrice") BigDecimal maxPrice,
                       @Param("difficulty") String difficulty,
                       Pageable pageable);

    List<Book> findByCategoryIgnoreCaseAndIdNot(String category, Long excludedId);

    List<Book> findTop20ByOrderByRatingDesc();

    List<Book> findByIdIn(List<Long> ids);
}
