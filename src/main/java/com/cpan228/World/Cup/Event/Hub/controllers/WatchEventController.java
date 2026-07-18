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

@Controller
public class WatchEventController {

    private final WatchEventRepository watchEventRepository;
    private final WatchEventService watchEventService;
    private final MatchService matchService;

    public WatchEventController(WatchEventRepository watchEventRepository, MatchService matchService,
            WatchEventService watchEventService) {
        this.watchEventRepository = watchEventRepository;
        this.matchService = matchService;
        this.watchEventService = watchEventService;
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
    public String createEvent(@Valid @ModelAttribute("watchEvent") WatchEvent watchEvent, BindingResult bindingResult,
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
    public String displayEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "ASC") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "all") String filterType,
            Model model) {

        Sort sorting = direction.equalsIgnoreCase("ASC") ? Sort.by(sort).ascending() : Sort.by(sort).descending();
        Pageable pageable = PageRequest.of(page, size, sorting);
        Page<WatchEvent> eventPage;

        switch (filterType) {
            case "title":
                eventPage = watchEventRepository.findByTitleContainingIgnoreCase(search != null ? search : "",
                        pageable);
                break;
            case "capacity":
                int cap = 0;
                try {
                    cap = Integer.parseInt(search);
                } catch (NumberFormatException e) {
                    cap = 0;
                }
                eventPage = watchEventRepository.findByCapacityGreaterThan(cap, pageable);
                break;
            case "largest":
                eventPage = watchEventRepository.findLargestEvents(pageable);
                break;
            case "venueCapacity":
                eventPage = watchEventRepository.findEventsByVenueAndCapacity(search != null ? search : "", 10,
                        pageable);
                break;
            default:
                eventPage = watchEventRepository.findAll(pageable);
                break;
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