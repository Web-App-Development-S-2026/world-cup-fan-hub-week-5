package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.service.MatchService;
import com.cpan228.World.Cup.Event.Hub.service.WatchEventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;

@Controller
public class WatchEventController {

    private final WatchEventService watchEventService;
    private final MatchService matchService;

    public WatchEventController(WatchEventService watchEventService, MatchService matchService) {
        this.watchEventService = watchEventService;
        this.matchService = matchService;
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
            // Pagination parameters
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            // Sorting parameters
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "ASC") String direction,
            // Search/Filter parameters
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "all") String filterType,
            Model model
    ) {
        Sort.Direction sortDir = Sort.Direction.fromString(direction);

        String[] sortValues = {"id", "title", "venue", "capacity", "eventTime"};

        if (!Arrays.asList(sortValues).contains(sort)) {
            sort = "id";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sort));

        Page<WatchEvent> eventPage;

        if ("title".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {
            eventPage = watchEventService.searchByTitleContainingIgnoreCase(search.trim(), pageable);

        } else if ("capacity".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {
            int capacity = 0;
            try {
                capacity = Integer.parseInt(search.trim());
            } catch (Exception e) {
                capacity = 0;
            }

            eventPage = watchEventService.searchByCapacityGreaterThan(capacity, pageable);

        } else if  (filterType.equalsIgnoreCase("largest")) {
            eventPage = watchEventService.searchLargestEvents(pageable);

        } else if (filterType.equalsIgnoreCase("venueCapacity") && search != null && !search.trim().isEmpty()) {
            eventPage = watchEventService.searchEventsByVenueAndCapacity(search.trim(), 10, pageable);

        } else {
            eventPage = watchEventService.getWatchEvents(pageable);
        }

        // Pass attributes to the Thymeleaf model
        model.addAttribute("events", eventPage.getContent());

        model.addAttribute("totalPages", eventPage.getTotalPages());
        model.addAttribute("totalElements", eventPage.getTotalElements());
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);

        model.addAttribute("hasPrevious", eventPage.hasPrevious());
        model.addAttribute("hasNext", eventPage.hasNext());

        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("filterType", filterType);

        return "events";
    }
}
