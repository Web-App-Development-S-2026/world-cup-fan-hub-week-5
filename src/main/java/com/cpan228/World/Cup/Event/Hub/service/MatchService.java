package com.cpan228.World.Cup.Event.Hub.service;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import java.time.LocalDateTime;

import com.cpan228.World.Cup.Event.Hub.model.Team;
import com.cpan228.World.Cup.Event.Hub.repository.MatchRepository;
import lombok.Getter;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Getter
public class MatchService {

  MatchRepository matchRepo;

  public MatchService(MatchRepository matchRepo) {

    this.matchRepo = matchRepo;

  }

  public void addMatch(Match match) {
    if (match.getStatus() == null || match.getStatus().isEmpty())
      match.setStatus("SCHEDULED");
    matchRepo.save(match);

  }

  public List<Match> getMatchList() {
    return matchRepo.findAll();
  }

  public Match getMatchById(Long id) {
    return matchRepo.findById(id).orElse(null);
  }

}
