package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.stat.dto.MatchAssignmentStatsDto;
import ar.edu.itba.pf.statis.stat.dto.MatchStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamMemberStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.TeamMemberService;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;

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

        return new TeamStatsDto(0, 0, 0, 0);
    }

    @Override
    public TeamMemberStatsDto getTeamMemberStats(
            long institutionId, long teamId, long memberId, Long requesterId) {
        // Access Control
        teamMemberService
                .getTeamMember(institutionId, teamId, memberId, requesterId)
                .orElseThrow(() -> new NotTeamMemberException(memberId, teamId));

        return new TeamMemberStatsDto(0, 0, 0);
    }

    @Override
    public MatchStatsDto getMatchStats(
            long institutionId, long teamId, long matchId, Long currentUserId) {
        // Acess Control
        matchService
                .getMatchById(institutionId, teamId, matchId, currentUserId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        return new MatchStatsDto(0, 0);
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

        return new MatchAssignmentStatsDto(0, 0, 0);
    }
}
