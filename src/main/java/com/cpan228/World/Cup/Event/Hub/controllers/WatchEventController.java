package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.service.MatchService;
import com.cpan228.World.Cup.Event.Hub.service.WatchEventService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;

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
    // @GetMapping("/events")
    // public String displayEvents(Model model) {
    //     model.addAttribute("events", watchEventService.searchDefault());
    //     return "events";
    // }

    @GetMapping("/events")
    public String displayEvents(
            @RequestParam(defaultValue = "0") int page, //default = 0
            @RequestParam(defaultValue = "5") int size, //default = 5
            @RequestParam(defaultValue = "id") String sort, //default = id
            @RequestParam(defaultValue = "ASC") String direction,//default = asc
            @RequestParam(required = false) String search,//optional search
            @RequestParam(defaultValue = "all") String filterType, Model model){

        Sort.Direction sortDir = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sort));


        Page<WatchEvent> eventPage;

        // conditionals:

        if ("title".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {
            //imported from WatchEventService
            eventPage = watchEventService.searchTitle(search.trim(), pageable);

        } else if ("capacity".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {
            int capacityLimit = 0;
            try {
                capacityLimit = Integer.parseInt(search.trim());
            } catch (NumberFormatException e) {
            }
            //imported from WatchEventService
            eventPage = watchEventService.searchCapacity(capacityLimit, pageable);
        } else if ("largest".equalsIgnoreCase(filterType)) {

                //imported from WatchEventService
            eventPage = watchEventService.searchEvents(pageable);
        } else if ("venueCapacity".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {

                //imported from WatchEventService
            eventPage = watchEventService.searchVenueAndCapacity(search.trim(), 10, pageable);
        } else {
            //imported from WatchEventService
            eventPage = watchEventService.searchDefault(pageable);

        }

        // pagination and sorting

        model.addAttribute("events", eventPage.getContent());
        model.addAttribute("totalPages", eventPage.getTotalPages());
        model.addAttribute("totalElements", eventPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("currentPage", page);
        model.addAttribute("hasPrevious", eventPage.hasPrevious());
        model.addAttribute("hasNext", eventPage.hasNext());

        // pass the parameters back to the view for paging and link building

        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("filterType", filterType);

        return "events";
    }
}