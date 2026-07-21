package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface WatchEventRepository extends JpaRepository<WatchEvent, Long> {

    // Search for watch events whose title contains the search term.
    Page<WatchEvent> findByTitleContainingIgnoreCase(
            String title,
            Pageable pageable
    );

    // Find watch events with a capacity greater than the entered value.
    Page<WatchEvent> findByCapacityGreaterThan(
            int capacity,
            Pageable pageable
    );

    // Display the largest watch events by capacity.
    @Query("""
            SELECT e
            FROM WatchEvent e
            ORDER BY e.capacity DESC
            """)
    Page<WatchEvent> findLargestEvents(Pageable pageable);

    // Search by venue and require a minimum capacity.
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