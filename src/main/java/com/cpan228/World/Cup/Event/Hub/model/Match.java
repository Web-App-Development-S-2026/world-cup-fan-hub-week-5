package com.cpan228.World.Cup.Event.Hub.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "MATCHES")
public class Match {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull(message = "Home team cannot be null")
  @ManyToOne
  @JoinColumn(name = "home_team_id")
  private Team homeTeam;

  @NotNull(message = "away team cannot be null")
  @ManyToOne
  @JoinColumn(name = "away_team_id")
  private Team awayTeam;

  @NotNull(message = "Date cannot be null")
  @FutureOrPresent(message = "Date time must be now or in the future")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private LocalDateTime matchTime;

  private String status;
  private int homeScore;
  private int awayScore;

}
