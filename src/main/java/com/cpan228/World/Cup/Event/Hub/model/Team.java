package com.cpan228.World.Cup.Event.Hub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Team {

  @Id
  private Long id;
  private String name;
  @Column(name = "group_name")
  private String group;
  private String confederation;

  @Column(name = "team_rank")
  private int rank;
  @Column(name = "flag_url")
  private String flagUrl;

}
