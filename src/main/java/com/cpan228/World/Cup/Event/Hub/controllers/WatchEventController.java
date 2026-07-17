package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.service.MatchService;
import com.cpan228.World.Cup.Event.Hub.service.WatchEventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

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
    public String createEvent(@Valid @ModelAttribute("watchEvent") WatchEvent watchEvent,
                              BindingResult bindingResult,
                              Model model) {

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
    public String displayEvents(Model model,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "5") int size,
                                @RequestParam(defaultValue = "id") String sort,
                                @RequestParam(defaultValue = "ASC") String direction,
                                @RequestParam(required = false) String search,
                                @RequestParam(defaultValue = "all") String filterType) {

        Sort sortOrder = direction.equalsIgnoreCase("DESC")
                ? Sort.by(sort).descending()
                : Sort.by(sort).ascending();

        Pageable pageable = PageRequest.of(page, size, sortOrder);

        Page<WatchEvent> eventPage;

        switch (filterType) {
            case "title":
                eventPage = watchEventService.findByTitle(search == null ? "" : search, pageable);
                break;

            case "capacity":
                int minCapacity;
                try {
                    minCapacity = Integer.parseInt(search);
                } catch (Exception e) {
                    minCapacity = 0;
                }
                eventPage = watchEventService.findByCapacity(minCapacity, pageable);
                break;

            case "largest":
                eventPage = watchEventService.findLargest(pageable);
                break;

            case "venueCapacity":
                String venueQuery = (search == null ? "" : search);
                int minCap = 20; // fixed minimum capacity
                eventPage = watchEventService.findByVenueAndCapacity(venueQuery, minCap, pageable);
                break;

            default:
                eventPage = watchEventService.getAll(pageable);
        }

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
