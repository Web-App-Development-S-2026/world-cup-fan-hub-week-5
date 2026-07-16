package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WatchEventRepository extends JpaRepository<WatchEvent, Long> {

    // Search event titles using a partial, case-insensitive match.
    Page<WatchEvent> findByTitleContainingIgnoreCase(
            String title,
            Pageable pageable
    );

    // Find events with capacity greater than the entered number.
    Page<WatchEvent> findByCapacityGreaterThan(
            int capacity,
            Pageable pageable
    );

    // Rank events from highest capacity to lowest capacity.
    @Query("SELECT e FROM WatchEvent e ORDER BY e.capacity DESC")
    Page<WatchEvent> findLargestEvents(Pageable pageable);

    // Search by partial venue name and a minimum capacity.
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
            Pageable pageable
    );
}