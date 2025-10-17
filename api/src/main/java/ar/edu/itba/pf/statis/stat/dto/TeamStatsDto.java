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
public class TeamStatsDto {

    private Integer wins;
    private Integer losses;
    private Integer draws;

    // Player stats
    private List<ShotZoneGoalPercentage> shotZoneGoalPercentage;
    private List<ShotResultGoalPercentage> shotResultGoalPercentage;

    // Goalkeeper stats
    private List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone;
    private List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult;

    // Shared stats
    private Integer matchesPlayed;
    private List<FoulCount> foulCount;
    private Double turnoverPerMatch;
}
