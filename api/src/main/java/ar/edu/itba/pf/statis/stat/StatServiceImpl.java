package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.stat.dto.MatchAssignmentStatsDto;
import ar.edu.itba.pf.statis.stat.dto.MatchStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamMemberStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;
import ar.edu.itba.pf.statis.stat.dto.FoulCount;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone;
import ar.edu.itba.pf.statis.stat.dto.ShotResultGoalPercentage;
import ar.edu.itba.pf.statis.stat.dto.ShotZoneGoalPercentage;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.TeamMemberService;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;

import org.springframework.stereotype.Service;

import java.util.List;

import ar.edu.itba.pf.statis.stat.dto.TeamMatchResultCount;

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

        final List<ShotZoneGoalPercentage> shotZoneGoalPercentage = statRepository.findGoalPercentagePerShotZoneByTeam(teamId);
        final List<ShotResultGoalPercentage> shotResultGoalPercentage = statRepository.findGoalPercentagePerShotResultByTeam(teamId);
        final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone = statRepository.findGoalkeeperSavesPercentagePerShotZoneByTeam(teamId);
        final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult = statRepository.findGoalkeeperSavesPercentagePerShotResultByTeam(teamId);
        final List<FoulCount> foulCount = statRepository.findFoulCountByTeam(teamId);

        return new TeamStatsDto(
                matchResults.getWins().intValue(),
                matchResults.getLosses().intValue(),
                matchResults.getDraws().intValue(),
                shotZoneGoalPercentage,
                shotResultGoalPercentage,
                goalkeeperSavesPerShotZone,
                goalkeeperSavesPerShotResult,
                (int) (matchResults.getWins() + matchResults.getLosses() + matchResults.getDraws()),
                foulCount
        );
    }

    @Override
    public TeamMemberStatsDto getTeamMemberStats(
            long institutionId, long teamId, long memberId, Long requesterId) {
        // Access Control
        teamMemberService
                .getTeamMember(institutionId, teamId, memberId, requesterId)
                .orElseThrow(() -> new NotTeamMemberException(memberId, teamId));

        final List<ShotZoneGoalPercentage> shotZoneGoalPercentage = statRepository.findGoalPercentagePerShotZoneByUser(memberId);
        final List<ShotResultGoalPercentage> shotResultGoalPercentage = statRepository.findGoalPercentagePerShotResultByUser(memberId);
        final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone = statRepository.findGoalkeeperSavesPercentagePerShotZoneByUser(memberId);
        final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult = statRepository.findGoalkeeperSavesPercentagePerShotResultByUser(memberId);
        final List<FoulCount> foulCount = statRepository.findFoulCountByUser(memberId);

        return new TeamMemberStatsDto(0, shotZoneGoalPercentage, shotResultGoalPercentage, goalkeeperSavesPerShotZone, goalkeeperSavesPerShotResult, 0, foulCount);
    }

    @Override
    public MatchStatsDto getMatchStats(
            long institutionId, long teamId, long matchId, Long currentUserId) {
        // Acess Control
        matchService
                .getMatchById(institutionId, teamId, matchId, currentUserId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        final List<ShotZoneGoalPercentage> shotZoneGoalPercentage = statRepository.findGoalPercentagePerShotZoneByMatch(matchId);
        final List<ShotResultGoalPercentage> shotResultGoalPercentage = statRepository.findGoalPercentagePerShotResultByMatch(matchId);
        final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone = statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatch(matchId);
        final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult = statRepository.findGoalkeeperSavesPercentagePerShotResultByMatch(matchId);
        final List<FoulCount> foulCount = statRepository.findFoulCountByMatch(matchId);

        return new MatchStatsDto(0, 0, shotZoneGoalPercentage, shotResultGoalPercentage, goalkeeperSavesPerShotZone, goalkeeperSavesPerShotResult, foulCount);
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

        final List<ShotZoneGoalPercentage> shotZoneGoalPercentage = statRepository.findGoalPercentagePerShotZoneByMatchAndUser(matchId, playerId);
        final List<ShotResultGoalPercentage> shotResultGoalPercentage = statRepository.findGoalPercentagePerShotResultByMatchAndUser(matchId, playerId);
        final List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone = statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatchAndUser(matchId, playerId);
        final List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult = statRepository.findGoalkeeperSavesPercentagePerShotResultByMatchAndUser(matchId, playerId);
        final List<FoulCount> foulCount = statRepository.findFoulCountByMatchAndUser(matchId, playerId);

        return new MatchAssignmentStatsDto(0, shotZoneGoalPercentage, shotResultGoalPercentage, goalkeeperSavesPerShotZone, goalkeeperSavesPerShotResult, 0, foulCount);
    }
}
