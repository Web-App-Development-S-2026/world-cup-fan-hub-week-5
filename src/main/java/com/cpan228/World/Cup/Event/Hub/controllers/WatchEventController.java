package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.model.WatchEvent;
import com.cpan228.World.Cup.Event.Hub.service.MatchService;
import com.cpan228.World.Cup.Event.Hub.service.WatchEventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
  public String createEvent(
      @Valid @ModelAttribute("watchEvent") WatchEvent watchEvent,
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
  public String displayEvents(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "5") int size,
      @RequestParam(defaultValue = "id") String sort,
      @RequestParam(defaultValue = "ASC") String direction,
      @RequestParam(defaultValue = "") String search,
      @RequestParam(defaultValue = "all") String filterType,
      Model model) {

    List<String> allowedSorts = List.of(
        "id",
        "title",
        "venue",
        "capacity",
        "eventTime");

    if (!allowedSorts.contains(sort)) {
      sort = "id";
    }

    Sort.Direction sortDirection;

    try {
      sortDirection = Sort.Direction.fromString(direction);
    } catch (IllegalArgumentException e) {
      sortDirection = Sort.Direction.ASC;
      direction = "ASC";
    }

    PageRequest pageable = PageRequest.of(
        page,
        size,
        Sort.by(sortDirection, sort));

    Page<WatchEvent> eventPage = watchEventService.searchEvents(
        search,
        filterType,
        pageable);

    model.addAttribute("events", eventPage.getContent());
    model.addAttribute("totalPages", eventPage.getTotalPages());
    model.addAttribute("totalElements", eventPage.getTotalElements());
    model.addAttribute("currentPage", eventPage.getNumber());
    model.addAttribute("pageSize", eventPage.getSize());
    model.addAttribute("hasPrevious", eventPage.hasPrevious());
    model.addAttribute("hasNext", eventPage.hasNext());
    model.addAttribute("search", search);
    model.addAttribute("sort", sort);
    model.addAttribute("direction", direction);
    model.addAttribute("filterType", filterType);

    return "events";
  }
}
