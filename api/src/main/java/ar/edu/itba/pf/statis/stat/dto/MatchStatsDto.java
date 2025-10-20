package ar.edu.itba.pf.statis.stat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchStatsDto {

    // Player stats
    private Integer homeGoals;
    private Integer awayGoals;
    private List<ShotZoneStats> shotZoneStats;
    private List<ShotResultStats> shotResultStats;

    // Goalkeeper stats
    private List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone;
    private List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult;

    // Shared stats
    private List<FoulCount> foulCount;
    private List<TurnoverCount> turnovers;
}
