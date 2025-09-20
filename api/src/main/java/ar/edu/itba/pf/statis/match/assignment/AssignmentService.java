package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.match.assignment.dto.AssignPlayerRequest;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentQuery;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface AssignmentService {

    /**
     * Assigns a player to a match.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match.
     * @param request The request containing the player ID to assign.
     * @param requesterId The ID of the user making the request.
     * @return The created Assignment entity.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the
     *     requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     * @throws ar.edu.itba.pf.statis.match.exception.PastMatchModificationException if the match is
     *     in the past and cannot be modified.
     * @throws ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotTeamMemberException if the player is
     *     not a member of the team.
     * @throws ar.edu.itba.pf.statis.match.assignment.exception.PlayerAlreadyAssignedException if the player is
     *     already assigned to the match.
     * @throws ar.edu.itba.pf.statis.match.assignment.exception.MaxAssignedPlayersExceededException if the match already has the maximum allowed number of assigned players.
     */
    Assignment assignPlayerToMatch(long institutionId, long teamId, long matchId, AssignPlayerRequest request, long requesterId);

    /**
     * Removes a player from a match.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match.
     * @param playerId The ID of the player to remove.
     * @param requesterId The ID of the user making the request.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the
     *     requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     * @throws ar.edu.itba.pf.statis.match.exception.PastMatchModificationException if the match is
     *     in the past and cannot be modified.
     * @throws ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException if the player is
     *     not assigned to the match.
     */
    void removePlayerFromMatch(long institutionId, long teamId, long matchId, long playerId, long requesterId);

    /**
     * Gets players assigned to a match with optional filtering and pagination.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match.
     * @param query The filter criteria (optional userId filter).
     * @param pageable The pagination information.
     * @param requesterId The ID of the user making the request.
     * @return A slice of Assignment entities.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     */
    Slice<Assignment> getMatchPlayers(long institutionId, long teamId, long matchId, AssignmentQuery query, Pageable pageable, long requesterId);
}
