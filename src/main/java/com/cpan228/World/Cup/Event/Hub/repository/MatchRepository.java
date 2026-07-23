package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.Match;
import com.cpan228.World.Cup.Event.Hub.model.Team;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MatchRepository extends CrudRepository<Match, Long> {
  @Override
  public List<Match> findAll();

}
