package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.stat.dto.FoulCount;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone;
import ar.edu.itba.pf.statis.stat.dto.MatchAssignmentStatsDto;
import ar.edu.itba.pf.statis.stat.dto.MatchScore;
import ar.edu.itba.pf.statis.stat.dto.MatchStatsDto;
import ar.edu.itba.pf.statis.stat.dto.ShotResultStats;
import ar.edu.itba.pf.statis.stat.dto.ShotZoneStats;
import ar.edu.itba.pf.statis.stat.dto.TeamMatchResultCount;
import ar.edu.itba.pf.statis.stat.dto.TeamMemberStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TurnoverCount;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.TeamMemberService;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StatServiceImpl implements StatService {

  private final StatRepository statRepository;
  private final TeamService teamService;
  private final TeamMemberService teamMemberService;
  private final MatchService matchService;
  private final AccessControlService accessControlService;

  public StatServiceImpl(
      TeamService teamService,
      StatRepository statRepository,
      TeamMemberService teamMemberService,
      MatchService matchService,
      AccessControlService accessControlService) {
    this.statRepository = statRepository;
    this.teamService = teamService;
    this.teamMemberService = teamMemberService;
    this.matchService = matchService;
    this.accessControlService = accessControlService;
  }

  @Override
  public TeamStatsDto getTeamStats(long institutionId, long teamId, Long requesterId) {
    // Access Control
    teamService
        .getTeamById(institutionId, teamId, requesterId)
        .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

    final TeamMatchResultCount matchResults = statRepository.findTeamMatchResults(teamId);

    final List<ShotZoneStats> shotZoneGoalPercentage =
        statRepository.findShotZoneStatsByTeam(teamId);
    final List<ShotResultStats> shotResultGoalPercentage =
        statRepository.findShotResultStatsByTeam(teamId);
    final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
        statRepository.findGoalkeeperSavesPercentagePerShotZoneByTeam(teamId);
    final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
        statRepository.findGoalkeeperSavesPercentagePerShotResultByTeam(teamId);
    final List<FoulCount> foulCount = statRepository.findFoulCountByTeam(teamId);
    final Integer turnovers = statRepository.findTurnoversByTeam(teamId);
    
    // Convert null values to 0
    final Long wins = matchResults != null && matchResults.getWins() != null ? matchResults.getWins() : 0L;
    final Long losses = matchResults != null && matchResults.getLosses() != null ? matchResults.getLosses() : 0L;
    final Long draws = matchResults != null && matchResults.getDraws() != null ? matchResults.getDraws() : 0L;
    final Long matchesPlayed = matchResults != null && matchResults.getMatchesPlayed() != null ? matchResults.getMatchesPlayed() : 0L;
    final Integer safeTurnovers = turnovers != null ? turnovers : 0;
    
    final double turnoverPerMatch =
        matchesPlayed == 0
            ? 0
            : (double) safeTurnovers / matchesPlayed;

    return new TeamStatsDto(
        wins.intValue(),
        losses.intValue(),
        draws.intValue(),
        shotZoneGoalPercentage,
        shotResultGoalPercentage,
        goalkeeperSavesPerShotZone,
        goalkeeperSavesPerShotResult,
        (int) (wins + losses + draws),
        foulCount,
        turnoverPerMatch);
  }

  @Override
  public TeamMemberStatsDto getTeamMemberStats(
      long institutionId, long teamId, long memberId, Long requesterId) {
    // Access Control
    teamMemberService
        .getTeamMember(institutionId, teamId, memberId, requesterId)
        .orElseThrow(() -> new NotTeamMemberException(memberId, teamId));

    final List<ShotZoneStats> shotZoneGoalPercentage =
        statRepository.findShotZoneStatsByUser(memberId);
    final List<ShotResultStats> shotResultGoalPercentage =
        statRepository.findShotResultStatsByUser(memberId);
    final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
        statRepository.findGoalkeeperSavesPercentagePerShotZoneByUser(memberId);
    final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
        statRepository.findGoalkeeperSavesPercentagePerShotResultByUser(memberId);
    final List<FoulCount> foulCount = statRepository.findFoulCountByUser(memberId);

    final Integer goals = statRepository.findGoalsByUser(memberId);
    final Integer matchesPlayed = statRepository.findMatchesPlayedByUser(memberId);

    // Convert null values to 0
    final Integer safeGoals = goals != null ? goals : 0;
    final Integer safeMatchesPlayed = matchesPlayed != null ? matchesPlayed : 0;

    return new TeamMemberStatsDto(
        safeGoals,
        shotZoneGoalPercentage,
        shotResultGoalPercentage,
        goalkeeperSavesPerShotZone,
        goalkeeperSavesPerShotResult,
        safeMatchesPlayed,
        foulCount);
  }

  @Override
  public MatchStatsDto getMatchStats(
      long institutionId, long teamId, long matchId, Long currentUserId) {
    // Acess Control
    matchService
        .getMatchById(institutionId, teamId, matchId, currentUserId)
        .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

    final List<ShotZoneStats> shotZoneGoalPercentage =
        statRepository.findShotZoneStatsByMatch(matchId);
    final List<ShotResultStats> shotResultGoalPercentage =
        statRepository.findShotResultStatsByMatch(matchId);
    final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
        statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatch(matchId);
    final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
        statRepository.findGoalkeeperSavesPercentagePerShotResultByMatch(matchId);
    final List<FoulCount> foulCount = statRepository.findFoulCountByMatch(matchId);
    final List<TurnoverCount> turnoverCount = statRepository.findTurnoverCountByMatch(matchId);

    final MatchScore matchScore = statRepository.findMatchScore(matchId);

    // Convert null values to 0
    final Integer homeGoals = matchScore != null && matchScore.getHomeGoals() != null ? matchScore.getHomeGoals() : 0;
    final Integer awayGoals = matchScore != null && matchScore.getAwayGoals() != null ? matchScore.getAwayGoals() : 0;

    return new MatchStatsDto(
        homeGoals,
        awayGoals,
        shotZoneGoalPercentage,
        shotResultGoalPercentage,
        goalkeeperSavesPerShotZone,
        goalkeeperSavesPerShotResult,
        foulCount,
        turnoverCount);
  }

  @Override
  public MatchAssignmentStatsDto getMatchAssignmentStats(
      long institutionId, long teamId, long matchId, long playerId, Long currentUserId) {
    // Access Control
    matchService
        .getMatchById(institutionId, teamId, matchId, currentUserId)
        .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

    if (!accessControlService.isAssigned(playerId, matchId)) {
      throw new PlayerNotAssignedException(playerId, matchId);
    }

    final List<ShotZoneStats> shotZoneGoalPercentage =
        statRepository.findShotZoneStatsByMatchAndUser(matchId, playerId);
    final List<ShotResultStats> shotResultGoalPercentage =
        statRepository.findShotResultStatsByMatchAndUser(matchId, playerId);
    final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
        statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatchAndUser(matchId, playerId);
    final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
        statRepository.findGoalkeeperSavesPercentagePerShotResultByMatchAndUser(matchId, playerId);
    final List<FoulCount> foulCount = statRepository.findFoulCountByMatchAndUser(matchId, playerId);
    final List<TurnoverCount> turnoverCount =
        statRepository.findTurnoverCountByMatchAndUser(matchId, playerId);

    final Integer goals = statRepository.findGoalsByMatchAndUser(matchId, playerId);

    // Convert null values to 0
    final Integer safeGoals = goals != null ? goals : 0;

    return new MatchAssignmentStatsDto(
        safeGoals,
        shotZoneGoalPercentage,
        shotResultGoalPercentage,
        goalkeeperSavesPerShotZone,
        goalkeeperSavesPerShotResult,
        foulCount,
        turnoverCount);
  }
}
