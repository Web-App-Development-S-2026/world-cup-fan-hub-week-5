package com.cpan228.World.Cup.Event.Hub.service;

import com.cpan228.World.Cup.Event.Hub.model.Team;
import com.cpan228.World.Cup.Event.Hub.repository.TeamRepositoryJDC;
import com.cpan228.World.Cup.Event.Hub.repository.TeamRepositoryJpa;
import lombok.Getter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Getter
public class TeamService {

  private List<Team> teams;

  private TeamRepositoryJpa repo;

  public TeamService(TeamRepositoryJpa repo) {
    this.repo = repo;
  }

  public Team getTeamById(Long id) {
    return repo.findById(id).orElse(null);
  }

  public List<Team> getTeams() {

    return repo.findAll();

  }

  // Custom methods

  public Page<Team> getTeams(Pageable pageable) {

    return repo.findAll(pageable);
  }

  public Page<Team> searchByNameIgnoringCase(String str, Pageable pageable) {
    return repo.findByNameContainingIgnoreCase(str, pageable);
  }

  public Page<Team> searchByRankLessThan(int rank, Pageable pageable) {
    return repo.findByRankLessThan(rank, pageable);
  }

  public Page<Team> searchTopTeams(Pageable pageable) {
    return repo.findTopTeams(pageable);
  }

  public Page<Team> searchEliteTeams(String conf, int rank, Pageable pageable) {
    return repo.findEliteTeams(conf, rank, pageable);
  }

}
