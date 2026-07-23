package com.cpan228.World.Cup.Event.Hub.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;

public interface WatchEventRepository extends JpaRepository<WatchEvent, Long> {

    // Search for events whose title contains the search text
    Page<WatchEvent> findByTitleContainingIgnoreCase(
            String title,
            Pageable pageable);

    // Find events with a capacity greater than the specified value
    Page<WatchEvent> findByCapacityGreaterThan(
            int capacity,
            Pageable pageable);

    // Display events from the largest capacity to the smallest
    @Query("SELECT e FROM WatchEvent e ORDER BY e.capacity DESC")
    Page<WatchEvent> findLargestEvents(Pageable pageable);

    // Search by venue and minimum capacity
    @Query("""
            SELECT e
            FROM WatchEvent e
            WHERE e.venue LIKE %?1%
              AND e.capacity >= ?2
            ORDER BY e.eventTime ASC
            """)
    Page<WatchEvent> findEventsByVenueAndCapacity(
            String venue,
            int minCapacity,
            Pageable pageable);
}