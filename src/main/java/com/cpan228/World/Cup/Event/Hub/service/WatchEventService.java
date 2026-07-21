package com.cpan228.World.Cup.Event.Hub.service;

import lombok.Getter;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Getter
public class WatchEventService {
    
    private WatchEventRepository repo;

    public WatchEventService(WatchEventRepository repo) {
        this.repo = repo;
    }

    public WatchEvent addWatchEvent(WatchEvent watchEvent) {
        return repo.save(watchEvent);
    }

    public List<WatchEvent> getWatchEvents() {
        return repo.findAll();
    }

    public Page<WatchEvent> getWatchEvents(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public Page<WatchEvent> searchByTitleIgnoringCase(String title, Pageable pageable) {
        return repo.findByTitleContainingIgnoreCase(title, pageable);
    }

    public Page<WatchEvent> searchByCapacityGreaterThan(int capacity, Pageable pageable) {
        return repo.findByCapacityGreaterThan(capacity, pageable);
    }

    public Page<WatchEvent> searchLargestEvents(Pageable pageable) {
        return repo.findLargestEvents(pageable);
    }

    public Page<WatchEvent> searchVenueAndCapacity(String venue, int capacity, Pageable pageable) {
        return repo.findEventsByVenueAndCapacity(venue, capacity, pageable);
    }
}