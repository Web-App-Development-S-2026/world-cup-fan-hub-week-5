package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.repository.WatchEventRepository;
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

import java.util.Set;

@Controller
public class WatchEventController {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "title", "venue", "capacity", "eventTime");

    private final WatchEventService watchEventService;
    private final MatchService matchService;
    private final WatchEventRepository watchEventRepository;

    public WatchEventController(WatchEventService watchEventService, MatchService matchService,
                                WatchEventRepository watchEventRepository) {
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
    public String createEvent(@Valid @ModelAttribute("watchEvent") WatchEvent watchEvent,
                              BindingResult bindingResult, Model model) {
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
            @RequestParam(required = false, defaultValue = "") String search,
            @RequestParam(defaultValue = "all") String filterType,
            Model model) {

        page = Math.max(page, 0);
        size = size > 0 ? size : 5;
        sort = ALLOWED_SORT_FIELDS.contains(sort) ? sort : "id";
        Sort.Direction sortDirection = "DESC".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        direction = sortDirection.name();

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        Page<WatchEvent> eventPage;

        switch (filterType) {
            case "title" -> eventPage = watchEventRepository
                    .findByTitleContainingIgnoreCase(search, pageable);
            case "capacity" -> {
                int capacity;
                try {
                    capacity = Integer.parseInt(search.trim());
                } catch (NumberFormatException ex) {
                    capacity = 0;
                }
                eventPage = watchEventRepository.findByCapacityGreaterThan(capacity, pageable);
            }
            case "largest" -> eventPage = watchEventRepository
                    .findLargestEvents(PageRequest.of(page, size));
            case "venueCapacity" -> eventPage = watchEventRepository
                    .findEventsByVenueAndCapacity(search, 10, PageRequest.of(page, size));
            default -> {
                filterType = "all";
                eventPage = watchEventRepository.findAll(pageable);
            }
        }

        model.addAttribute("events", eventPage.getContent());
        model.addAttribute("totalPages", eventPage.getTotalPages());
        model.addAttribute("totalElements", eventPage.getTotalElements());
        model.addAttribute("currentPage", eventPage.getNumber());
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
