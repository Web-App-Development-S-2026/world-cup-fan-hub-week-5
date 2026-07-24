package com.cpan228.World.Cup.Event.Hub.service;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;
import lombok.Getter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Getter
public class WatchEventService {

    private final WatchEventRepository repo;

    public WatchEventService(WatchEventRepository repo) {
        this.repo = repo;
    }

    public List<WatchEvent> getWatchEvents() {
        return repo.findAll();
    }

    public Page<WatchEvent> getWatchEvents(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public void addWatchEvent(WatchEvent event) {
        repo.save(event);
    }

    // Custom methods

    public Page<WatchEvent> searchByTitleIgnoringCase(String title, Pageable pageable) {
        return repo.findByTitleContainingIgnoreCase(title, pageable);
    }

    public Page<WatchEvent> searchByCapacityGreaterThan(int capacity, Pageable pageable) {
        return repo.findByCapacityGreaterThan(capacity, pageable);
    }

    public Page<WatchEvent> searchLargestEvents(Pageable pageable) {
        return repo.findLargestEvents(pageable);
    }

    public Page<WatchEvent> searchByVenueAndCapacity(String venue, int minCapacity, Pageable pageable) {
        return repo.findEventsByVenueAndCapacity(venue, minCapacity, pageable);
    }
}