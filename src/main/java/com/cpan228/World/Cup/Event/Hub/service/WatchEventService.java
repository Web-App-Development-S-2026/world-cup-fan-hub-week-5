package com.cpan228.World.Cup.Event.Hub.service;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WatchEventService {

    private final WatchEventRepository watchEventRepository;

    public WatchEventService(
            WatchEventRepository watchEventRepository
    ) {
        this.watchEventRepository = watchEventRepository;
    }

    // Existing non-paginated method
    public List<WatchEvent> getWatchEvents() {
        return watchEventRepository.findAll();
    }

    // Get all events with pagination and sorting
    public Page<WatchEvent> getWatchEvents(Pageable pageable) {
        return watchEventRepository.findAll(pageable);
    }

    // Search event titles
    public Page<WatchEvent> searchByTitle(
            String title,
            Pageable pageable
    ) {
        return watchEventRepository
                .findByTitleContainingIgnoreCase(title, pageable);
    }

    // Find events over a capacity
    public Page<WatchEvent> searchByCapacity(
            int capacity,
            Pageable pageable
    ) {
        return watchEventRepository
                .findByCapacityGreaterThan(capacity, pageable);
    }

    // Find the largest events
    public Page<WatchEvent> getLargestEvents(Pageable pageable) {
        return watchEventRepository.findLargestEvents(pageable);
    }

    // Search venue and enforce a minimum capacity
    public Page<WatchEvent> searchByVenueAndCapacity(
            String venue,
            int minCapacity,
            Pageable pageable
    ) {
        return watchEventRepository.findEventsByVenueAndCapacity(
                venue,
                minCapacity,
                pageable
        );
    }

    public void addWatchEvent(WatchEvent event) {
        watchEventRepository.save(event);
    }
}