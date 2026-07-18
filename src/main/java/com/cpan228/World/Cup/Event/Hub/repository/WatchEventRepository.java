package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

@Repository
public interface WatchEventRepository extends JpaRepository<WatchEvent, Long> {

    @Query("SELECT t FROM WatchEvent t WHERE UPPER(t.title) LIKE UPPER(CONCAT('%', :title, '%'))")
    Page<WatchEvent> findByTitleContainingIgnoreCase(@Param("title") String title, Pageable pageable);

    @Query("SELECT t FROM WatchEvent t WHERE t.capacity > :cap")
    Page<WatchEvent> findByCapacityGreaterThan(@Param("cap") int capacity, Pageable pageable);

    @Query("SELECT e FROM WatchEvent e ORDER BY e.capacity DESC")
    Page<WatchEvent> findLargestEvents(Pageable pageable);

    @Query("SELECT e FROM WatchEvent e WHERE e.venue LIKE %?1% AND e.capacity >= ?2 ORDER BY e.eventTime ASC")
    Page<WatchEvent> findEventsByVenueAndCapacity(String venue, int minCapacity, Pageable pageable);
}
