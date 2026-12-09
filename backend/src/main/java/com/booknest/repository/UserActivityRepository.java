package com.booknest.repository;

import com.booknest.entity.ActivityType;
import com.booknest.entity.UserActivity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    List<UserActivity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<UserActivity> findByUserIdAndActivityType(Long userId, ActivityType activityType);

    long countByUserIdAndActivityType(Long userId, ActivityType activityType);

    boolean existsByUserIdAndBookIdAndActivityType(Long userId, Long bookId, ActivityType activityType);

    @Query("""
           select b.category, count(a) as cnt
           from UserActivity a join a.book b
           where a.user.id = :userId and a.activityType in :types
           group by b.category
           order by cnt desc
           """)
    List<Object[]> topCategoriesByActivity(@Param("userId") Long userId, @Param("types") List<ActivityType> types);

    boolean existsByUserId(Long userId);
}
