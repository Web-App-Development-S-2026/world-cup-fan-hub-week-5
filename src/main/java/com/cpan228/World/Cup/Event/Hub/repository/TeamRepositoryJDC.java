package com.cpan228.World.Cup.Event.Hub.repository;

import com.cpan228.World.Cup.Event.Hub.model.Team;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class TeamRepositoryJDC {

  private final JdbcTemplate jdbcTemplate;

  public TeamRepositoryJDC(JdbcTemplate template) {
    jdbcTemplate = template;
  }

  private RowMapper<Team> teamRowMapper = (rs, rowNum) -> {

    return new Team(rs.getLong("id"),
        rs.getString("name"),
        rs.getString("group_name"),
        rs.getString("confederation"),
        rs.getInt("team_rank"),
        rs.getString("flag_url"));
  };

  // private RowMapper<Team> teamRow = new RowMapper<Team>() {
  // @Override
  // public Team mapRow(ResultSet rs, int rowNum) throws SQLException {
  // return new Team(rs.getLong("id"),
  // rs.getString("name"),
  // rs.getString("group_name"),
  // rs.getString("confederation"),
  // rs.getInt("team_rank"),
  // rs.getString("flag_url"));
  // }
  // };

  // Rowmapper

  // FindById

  public Team findById(Long id) {
    String sql = "Select id, name, group_name, confederation, team_rank, flag_url from Team where id=? ";
    List<Team> teams = jdbcTemplate.query(sql, teamRowMapper, id);
    return teams.isEmpty() ? null : teams.get(0);
  }

  // findAll

  public List<Team> findAll() {
    String sql = "Select * from Team";

    return jdbcTemplate.query(sql, teamRowMapper);

  }

}
