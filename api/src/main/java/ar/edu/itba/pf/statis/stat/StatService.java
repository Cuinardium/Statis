package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.stat.dto.MatchAssignmentStatsDto;
import ar.edu.itba.pf.statis.stat.dto.MatchStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamMemberStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;

public interface StatService {
    /**
     * Get statistics for a team.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param requesterId The ID of the current user.
     * @return The statistics for the team.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     */
    TeamStatsDto getTeamStats(long institutionId, long teamId, Long requesterId);

    /**
     * Get statistics for a team member.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param memberId The ID of the member.
     * @param requesterId The ID of the current user.
     * @return The statistics for the team member.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException if the member
     *     does not exist in the team.
     */
    TeamMemberStatsDto getTeamMemberStats(
            long institutionId, long teamId, long memberId, Long requesterId);

    /**
     * Get statistics for a match.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match.
     * @param requesterId The ID of the current user.
     * @return The statistics for the match.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     */
    MatchStatsDto getMatchStats(long institutionId, long teamId, long matchId, Long requesterId);

    /**
     * Get statistics for a match assignment.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match.
     * @param playerId The ID of the player.
     * @param requesterId The ID of the current user.
     * @return The statistics for the match assignment.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     * @throws ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException if the
     *     player is not assigned to the match.
     */
    MatchAssignmentStatsDto getMatchAssignmentStats(
            long institutionId, long teamId, long matchId, long playerId, Long requesterId);
}
