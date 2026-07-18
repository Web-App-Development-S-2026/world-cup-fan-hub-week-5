package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.Team;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface WatchEventRepository extends JpaRepository<WatchEvent, Long> {

    public Page<WatchEvent> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    public Page<WatchEvent> findByCapacityGreaterThan(int capacity, Pageable pageable);

    @Query("SELECT e FROM WatchEvent e ORDER BY e.capacity DESC")
    public Page<WatchEvent> findLargestEvents(Pageable pageable);

    @Query("SELECT e FROM WatchEvent e WHERE e.venue LIKE %?1% AND e.capacity >= ?2 ORDER BY e.eventTime ASC")
    public Page<WatchEvent> findEventsByVenueAndCapacity(String venue, int minCapacity, Pageable pageable);
}