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

    public WatchEventService(WatchEventRepository watchEventRepository) {
        this.watchEventRepository = watchEventRepository;
    }

    // Existing methods
    public List<WatchEvent> getWatchEvents() {
        return watchEventRepository.findAll();
    }

    public void addWatchEvent(WatchEvent event) {
        watchEventRepository.save(event);
    }

    // Pagination
    public Page<WatchEvent> findAll(Pageable pageable) {
        return watchEventRepository.findAll(pageable);
    }

    // Search by title
    public Page<WatchEvent> findByTitle(String title, Pageable pageable) {
        return watchEventRepository.findByTitleContainingIgnoreCase(title, pageable);
    }

    // Capacity filter
    public Page<WatchEvent> findByCapacity(int capacity, Pageable pageable) {
        return watchEventRepository.findByCapacityGreaterThan(capacity, pageable);
    }

    // Largest events
    public Page<WatchEvent> findLargestEvents(Pageable pageable) {
        return watchEventRepository.findLargestEvents(pageable);
    }

    // Venue + Capacity
    public Page<WatchEvent> findVenueCapacity(String venue,
                                              int minCapacity,
                                              Pageable pageable) {

        return watchEventRepository.findEventsByVenueAndCapacity(
                venue,
                minCapacity,
                pageable);
    }
}