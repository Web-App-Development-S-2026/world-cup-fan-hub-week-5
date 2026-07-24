package com.cpan228.World.Cup.Event.Hub.service;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class WatchEventService {

    private final WatchEventRepository watchEventRepository;

    public WatchEventService(WatchEventRepository watchEventRepository) {
        this.watchEventRepository = watchEventRepository;
    }

    // Get all events
    public Page<WatchEvent> getWatchEvents(Pageable pageable) {
        return watchEventRepository.findAll(pageable);
    }

    // Create event
    public void addWatchEvent(WatchEvent event) {
        watchEventRepository.save(event);
    }

    // Search by title
    public Page<WatchEvent> findByTitleContainingIgnoreCase(
            String title,
            Pageable pageable) {

        return watchEventRepository.findByTitleContainingIgnoreCase(
                title,
                pageable);
    }

    // Filter by capacity
    public Page<WatchEvent> findByCapacityGreaterThan(
            int capacity,
            Pageable pageable) {

        return watchEventRepository.findByCapacityGreaterThan(
                capacity,
                pageable);
    }

    // Largest events
    public Page<WatchEvent> findLargestEvents(Pageable pageable) {

        return watchEventRepository.findLargestEvents(pageable);
    }

    // Venue + minimum capacity
    public Page<WatchEvent> findEventsByVenueAndCapacity(
            String venue,
            int minCapacity,
            Pageable pageable) {

        return watchEventRepository.findEventsByVenueAndCapacity(
                venue,
                minCapacity,
                pageable);
    }
}

   