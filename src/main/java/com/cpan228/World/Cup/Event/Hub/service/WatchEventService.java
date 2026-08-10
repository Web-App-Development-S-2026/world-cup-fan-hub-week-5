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

    public Page<WatchEvent> getWatchEvents(Pageable pageable) {
        return watchEventRepository.findAll(pageable);
    }

    public void addWatchEvent(WatchEvent event) {
        watchEventRepository.save(event);
    }
}