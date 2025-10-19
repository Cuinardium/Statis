package ar.edu.itba.pf.statis.stat.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MatchAssignmentStatsDto {

    // Player stats
    private Integer goals;
    private List<ShotZoneStats> shotZoneGoalPercentage;
    private List<ShotResultStats> shotResultGoalPercentage;

    // Goalkeeper stats
    private List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone;
    private List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult;

    // Shared stats
    private List<FoulCount> foulCount;
    private List<TurnoverCount> turnovers;
}
