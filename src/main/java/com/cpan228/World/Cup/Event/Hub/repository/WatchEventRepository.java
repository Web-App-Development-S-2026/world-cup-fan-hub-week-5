package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface WatchEventRepository extends JpaRepository<WatchEvent, Long> {
    // find by title
    Page<WatchEvent> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    // find by capacity greater than a specific value
    Page<WatchEvent> findByCapacityGreaterThan(int capacity, Pageable pageable);

    // find largest events ordered by descending capacity
    @Query("SELECT e FROM WatchEvent e ORDER BY e.capacity DESC")
    Page<WatchEvent> findLargestEvents(Pageable pageable);

    // find events matching venue and minimum capacity
    @Query("SELECT e FROM WatchEvent e WHERE e.venue LIKE %?1% AND e.capacity >= ?2 ORDER BY e.eventTime ASC")
    Page<WatchEvent> findEventsByVenueAndCapacity(String venue, int minCapacity, Pageable pageable);
}

