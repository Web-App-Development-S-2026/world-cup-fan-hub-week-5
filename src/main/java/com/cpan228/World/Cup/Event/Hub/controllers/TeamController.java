package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Team;
import com.cpan228.World.Cup.Event.Hub.service.TeamService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TeamController {

    private TeamService teamService;

    public TeamController(TeamService service) {
        this.teamService = service;
    }

    @GetMapping("/")
    public String displayTeams(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "rank") String sort,
            @RequestParam(defaultValue = "ASC") String direction,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "all") String filterType, Model model) {

        Sort.Direction sortDir = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sort));

        // We need a way to route the requests to the appropriate repo query

        Page<Team> teamPage;

        // conditionals:

        if ("name".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {

            teamPage = teamService.searchByNameIgnoringCase(search.trim(), pageable);

        } else if ("rank".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {
            int rankLimit = 180;
            try {
                rankLimit = Integer.parseInt(search.trim());
            } catch (NumberFormatException e) {
                // Keep default rank limit if input is not a valid integer
            }
            teamPage = teamService.searchByRankLessThan(rankLimit, pageable);
        } else if ("top".equalsIgnoreCase(filterType)) {

            teamPage = teamService.searchTopTeams(pageable);
        } else if ("elite".equalsIgnoreCase(filterType) && search != null && !search.trim().isEmpty()) {

            teamPage = teamService.searchEliteTeams(search.trim(), 20, pageable);
        } else {

            teamPage = teamService.getTeams(pageable);

        }

        String pageTitle = "World Cup Hub";
        model.addAttribute("pageTitle", pageTitle);

        // pagination and sorting

        model.addAttribute("teams", teamPage.getContent());
        model.addAttribute("totalPages", teamPage.getTotalPages());
        model.addAttribute("totalElement", teamPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("currentPage", page);
        model.addAttribute("hasPrevious", teamPage.hasPrevious());
        model.addAttribute("hasNext", teamPage.hasNext());

        // pass the parameters back to the view for paging and link building

        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        model.addAttribute("filterType", filterType);

        return "home";
    }

}
