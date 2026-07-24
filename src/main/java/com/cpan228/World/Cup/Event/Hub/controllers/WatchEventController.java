package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;
import com.cpan228.World.Cup.Event.Hub.service.MatchService;
import com.cpan228.World.Cup.Event.Hub.service.WatchEventService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Controller
public class WatchEventController {

    private final WatchEventService watchEventService;
    private final MatchService matchService;
    private final WatchEventRepository watchEventRepository;

    public WatchEventController(WatchEventService watchEventService, MatchService matchService, WatchEventRepository watchEventRepository) {
        this.watchEventService = watchEventService;
        this.matchService = matchService;
        this.watchEventRepository = watchEventRepository;
    }

    @GetMapping("/create-event")
    public String displayCreateEvent(Model model) {
        WatchEvent watchEvent = new WatchEvent();
        watchEvent.setMatch(new Match());
        model.addAttribute("watchEvent", watchEvent);
        model.addAttribute("matches", matchService.getMatchList());
        return "create-event";
    }

    @PostMapping("/create-event")
    public String createEvent(@Valid @ModelAttribute("watchEvent") WatchEvent watchEvent, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("matches", matchService.getMatchList());
            return "create-event";
        }
        if (watchEvent.getMatch() != null && watchEvent.getMatch().getId() != null) {
            Match match = matchService.getMatchById(watchEvent.getMatch().getId());
            watchEvent.setMatch(match);
        }
        watchEventService.addWatchEvent(watchEvent);
        return "redirect:/events";
    }

    @GetMapping("/events")
    public String displayEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "ASC") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "all") String filterType,
            Model model) {

        // Determining the sort direction
        Sort.Direction sortDirection = direction.equalsIgnoreCase("DESC") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<WatchEvent> eventPage;

        // route the requests to appropriate repository queries based on the filterType
        if (search != null && !search.trim().isEmpty()) {
            switch (filterType) {
                case "title":
                    eventPage = watchEventRepository.findByTitleContainingIgnoreCase(search, pageable);
                    break;
                case "capacity":
                    int capacity = 0;
                    try {
                        capacity = Integer.parseInt(search);
                    } catch (NumberFormatException e) {
                        // default to 0
                    }
                    eventPage = watchEventRepository.findByCapacityGreaterThan(capacity, pageable);
                    break;
                case "venueCapacity":
                    // Use search as venue query with a minimum capacity of 10
                    eventPage = watchEventRepository.findEventsByVenueAndCapacity(search, 10, pageable);
                    break;
                case "largest":
                    eventPage = watchEventRepository.findLargestEvents(pageable);
                    break;
                default:
                    eventPage = watchEventRepository.findAll(pageable);
            }
        } else if (filterType.equals("largest")) {
            // largest does not require a search term
            eventPage = watchEventRepository.findLargestEvents(pageable);
        } else {
            // empty search query defaults to displaying all events
            eventPage = watchEventRepository.findAll(pageable);
        }

        // Pass attributes to model
        model.addAttribute("events", eventPage.getContent());
        model.addAttribute("totalPages", eventPage.getTotalPages());
        model.addAttribute("totalElements", eventPage.getTotalElements());
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("hasPrevious", eventPage.hasPrevious());
        model.addAttribute("hasNext", eventPage.hasNext());
        
        // Pass back current parameters to preserve them during pagination and sorting clicks
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("filterType", filterType);

        return "events";
    }
}
