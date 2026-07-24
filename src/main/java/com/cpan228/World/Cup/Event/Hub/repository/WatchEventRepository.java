package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface WatchEventRepository extends JpaRepository<WatchEvent, Long> {

    // Search by title
    Page<WatchEvent> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // Capacity greater than
    Page<WatchEvent> findByCapacityGreaterThan(Integer capacity, Pageable pageable);

    // Largest events
    @Query("SELECT e FROM WatchEvent e ORDER BY e.capacity DESC")
    Page<WatchEvent> findLargestEvents(Pageable pageable);

    // Venue + minimum capacity
    @Query("""
            SELECT e
            FROM WatchEvent e
            WHERE LOWER(e.venue) LIKE LOWER(CONCAT('%', ?1, '%'))
            AND e.capacity >= ?2
            ORDER BY e.eventTime ASC
            """)
    Page<WatchEvent> findEventsByVenueAndCapacity(
            String venue,
            Integer minCapacity,
            Pageable pageable
    );

}