package com.cpan228.World.Cup.Event.Hub.repository;

import  com.cpan228.World.Cup.Event.Hub.model.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TeamRepositoryJpa extends JpaRepository<Team, Long> {
    @Override
    List<Team> findAll();

    // Finding teams by confederation
    List<Team> findByConfederation(String conf);

    // this is a derived query
    Page<Team> findByRankLessThan(int rank, Pageable pageable);
    // This is a derived query
    Page<Team> findByNameContainingIgnoreCase(String str, Pageable pageable);

    // Uses entity class 'Team' and property 'confederation' (not TEAM table /
    // confederation column)
    @Query("SELECT t FROM Team t WHERE t.confederation = :conf AND t.rank < :maxRank ORDER BY t.name ASC")
    Page<Team> findEliteTeams(@Param("conf") String confederation, @Param("maxRank") int maxRank, Pageable pageable);

    @Query("SELECT t FROM Team t Order by t.rank ASC")
    Page<Team> findTopTeams(Pageable pageable);

}
