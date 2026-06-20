package com.analytics.app.repository;

import com.analytics.app.entity.Event;
import com.analytics.app.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    long countByUser(User user);

    @Query("SELECT COUNT(DISTINCT e.page) FROM Event e WHERE e.user = :user")
    long countUniquePagesByUser(@Param("user") User user);

    long countByUserAndTimestampGreaterThanEqual(User user, LocalDateTime timestamp);

    @Query("SELECT e.page as page, COUNT(e) as count FROM Event e WHERE e.user = :user GROUP BY e.page ORDER BY COUNT(e) DESC")
    List<Object[]> findTopPagesByUser(@Param("user") User user, Pageable pageable);

    List<Event> findByUser(User user);

    @Query("SELECT e.eventType, COUNT(e) FROM Event e WHERE e.user = :user GROUP BY e.eventType ORDER BY COUNT(e) DESC")
    List<Object[]> countByEventTypeForUser(@Param("user") User user);

    List<Event> findTop20ByUserOrderByTimestampDesc(User user);
}
