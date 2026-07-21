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

    private final WatchEventService watchEventService;
    private final MatchService matchService;
    private final WatchEventRepository watchEventRepository;

    public WatchEventController(
            WatchEventService watchEventService,
            MatchService matchService,
            WatchEventRepository watchEventRepository
    ) {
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
    public String createEvent(
            @Valid @ModelAttribute("watchEvent") WatchEvent watchEvent,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("matches", matchService.getMatchList());
            return "create-event";
        }

        if (watchEvent.getMatch() != null
                && watchEvent.getMatch().getId() != null) {

            Match match = matchService.getMatchById(
                    watchEvent.getMatch().getId()
            );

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
            Model model
    ) {

        /*
         * Prevent invalid page numbers and page sizes from causing errors.
         */
        if (page < 0) {
            page = 0;
        }

        if (size < 1) {
            size = 5;
        }

        /*
         * Only allow sorting by fields that exist in WatchEvent.
         */
        Set<String> allowedSortFields = Set.of(
                "id",
                "title",
                "venue",
                "capacity",
                "eventTime"
        );

        if (!allowedSortFields.contains(sort)) {
            sort = "id";
        }

        /*
         * Accept only ASC or DESC as the sorting direction.
         */
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            sortDirection = Sort.Direction.ASC;
            direction = "ASC";
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sort)
        );

        Page<WatchEvent> eventPage;

        String cleanedSearch = search == null ? "" : search.trim();

        /*
         * Select the correct repository query based on filterType.
         */
        switch (filterType) {

            case "title":
                eventPage =
                        watchEventRepository.findByTitleContainingIgnoreCase(
                                cleanedSearch,
                                pageable
                        );
                break;

            case "capacity":
                int minimumCapacity;

                try {
                    minimumCapacity = Integer.parseInt(cleanedSearch);
                } catch (NumberFormatException exception) {
                    minimumCapacity = 0;
                }

                eventPage =
                        watchEventRepository.findByCapacityGreaterThan(
                                minimumCapacity,
                                pageable
                        );
                break;

            case "largest":
                /*
                 * The custom query already orders events by capacity
                 * from largest to smallest.
                 */
                Pageable largestPageable = PageRequest.of(page, size);

                eventPage =
                        watchEventRepository.findLargestEvents(
                                largestPageable
                        );
                break;

            case "venueCapacity":
                /*
                 * This lab uses 10 as the fixed minimum capacity.
                 */
                int fixedMinimumCapacity = 10;

                Pageable venuePageable = PageRequest.of(page, size);

                eventPage =
                        watchEventRepository.findEventsByVenueAndCapacity(
                                cleanedSearch,
                                fixedMinimumCapacity,
                                venuePageable
                        );
                break;

            default:
                filterType = "all";
                eventPage = watchEventRepository.findAll(pageable);
                break;
        }

        /*
         * Send pagination, sorting, and filtering information
         * to the Thymeleaf template.
         */
        model.addAttribute("events", eventPage.getContent());
        model.addAttribute("totalPages", eventPage.getTotalPages());
        model.addAttribute("totalElements", eventPage.getTotalElements());
        model.addAttribute("currentPage", eventPage.getNumber());
        model.addAttribute("pageSize", eventPage.getSize());
        model.addAttribute("hasPrevious", eventPage.hasPrevious());
        model.addAttribute("hasNext", eventPage.hasNext());

        model.addAttribute("search", cleanedSearch);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction.toUpperCase());
        model.addAttribute("filterType", filterType);

        return "events";
    }
}