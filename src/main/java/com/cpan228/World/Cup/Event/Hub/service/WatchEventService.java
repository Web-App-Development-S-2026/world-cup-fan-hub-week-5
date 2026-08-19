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

    public List<WatchEvent> getWatchEvents() {
        return watchEventRepository.findAll();
    }

    public void addWatchEvent(WatchEvent event) {
        watchEventRepository.save(event);
    }

    public Page<WatchEvent> getWatchEvents(Pageable pageable) {
        return watchEventRepository.findAll(pageable);
    }

    public Page<WatchEvent> searchByTitle(
            String title,
            Pageable pageable
    ) {
        return watchEventRepository
                .findByTitleContainingIgnoreCase(title, pageable);
    }

    public Page<WatchEvent> searchByCapacity(
            int capacity,
            Pageable pageable
    ) {
        return watchEventRepository
                .findByCapacityGreaterThan(capacity, pageable);
    }

    public Page<WatchEvent> getLargestEvents(Pageable pageable) {
        return watchEventRepository.findLargestEvents(pageable);
    }

    public Page<WatchEvent> searchByVenueAndCapacity(
            String venue,
            int minCapacity,
            Pageable pageable
    ) {
        return watchEventRepository
                .findEventsByVenueAndCapacity(
                        venue,
                        minCapacity,
                        pageable
                );
    }
}