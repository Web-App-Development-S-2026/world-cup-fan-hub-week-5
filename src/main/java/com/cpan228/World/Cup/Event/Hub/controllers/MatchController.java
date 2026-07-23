package com.cpan228.World.Cup.Event.Hub.controllers;

import com.cpan228.World.Cup.Event.Hub.model.Team;
import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.service.MatchService;
import com.cpan228.World.Cup.Event.Hub.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class MatchController {

  private MatchService matchService;
  private TeamService teamService;

  public MatchController(MatchService matchService, TeamService teamService) {
    this.matchService = matchService;
    this.teamService = teamService;
  }

  @GetMapping("create-match")
  public String displayCreateMatch(Model model) {
    model.addAttribute("match", new Match());
    model.addAttribute("teams", teamService.getTeams());
    return "create-match";
  }

  @PostMapping("/create-match")
  public String createMatch(@Valid @ModelAttribute("match") Match match, BindingResult result, Model model) {
    Team homeTeam = null, awayTeam = null;

    if (match.getHomeTeam() == null || match.getHomeTeam().getId() == null) {
      result.rejectValue("homeTeam.id", "error.homeTeam", "Home Team cannot be null");
    } else {
      homeTeam = teamService.getTeamById(match.getHomeTeam().getId());
      if (homeTeam != null) {
        match.setHomeTeam(homeTeam);

      } else {
        result.rejectValue("homeTeam.id", "error.homeTeam", "Home Team cannot be null");

      }

    }

    if (match.getAwayTeam() == null || match.getAwayTeam().getId() == null) {
      result.rejectValue("awayTeam.id", "error.awayTeam", "Away Team cannot be null");
    } else {
      awayTeam = teamService.getTeamById(match.getAwayTeam().getId());
      if (awayTeam != null) {
        match.setAwayTeam(awayTeam);

      } else {
        result.rejectValue("awayTeam.id", "error.awayTeam", "Away Team cannot be null");

      }

    }

    // we don't want home and away to be the same team

    if (homeTeam != null && awayTeam != null && homeTeam.getId().equals(awayTeam.getId())) {
      result.rejectValue("awayTeam.id", "error.awayTeam", "Away Team cannot be the same as home team");
    }

    if (result.hasErrors()) {
      model.addAttribute("teams", teamService.getTeams());
      return "create-match";
    }

    matchService.addMatch(match);
    return "redirect:/matches";

  }

  @GetMapping("/matches")
  public String displayMatches(Model model) {
    model.addAttribute("matches", this.matchService.getMatchList());
    return "matches";
  }

}
