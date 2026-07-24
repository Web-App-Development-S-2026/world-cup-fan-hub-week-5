package com.cpan228.World.Cup.Event.Hub.service;

import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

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

  public Page<WatchEvent> searchEvents(
      String search,
      String filterType,
      Pageable pageable) {

    switch (filterType) {

      case "title":
        return watchEventRepository
            .findByTitleContainingIgnoreCase(
                search,
                PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by("title").ascending()));

      case "capacity":
        int capacity;

        try {
          capacity = Integer.parseInt(search);
        } catch (Exception e) {
          capacity = 0;
        }

        return watchEventRepository
            .findByCapacityGreaterThan(capacity, pageable);

      case "largest":
        return watchEventRepository
            .findLargestEvents(pageable);

      case "venueCapacity":
        return watchEventRepository
            .findEventsByVenueAndCapacity(
                search,
                10,
                pageable);

      default:
        return watchEventRepository.findAll(pageable);
    }
  }
}
