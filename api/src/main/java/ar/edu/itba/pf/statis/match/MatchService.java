package ar.edu.itba.pf.statis.match;

import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.UpdateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.MatchQuery;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface MatchService {

    /**
     * Creates a new match for a team.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param createMatchRequest The match creation request.
     * @param requesterId The ID of the user creating the match.
     * @return The created match.
     */
    Match createMatch(long institutionId, long teamId, CreateMatchRequest createMatchRequest, long requesterId);

    /**
     * Retrieves a match by its ID.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match.
     * @param requesterId The ID of the user requesting the match.
     * @return The match.
     */
    Match getMatchById(long institutionId, long teamId, long matchId, long requesterId);

    /**
     * Finds matches for a team with optional query filtering.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param query The query object containing filter parameters (e.g., date).
     * @param pageable The pagination information.
     * @param requesterId The ID of the user requesting the matches.
     * @return A slice of matches.
     */
    Slice<Match> findMatches(long institutionId, long teamId, MatchQuery query, Pageable pageable, long requesterId);

    /**
     * Updates an existing match.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match to update.
     * @param updateMatchRequest The match update request.
     * @param requesterId The ID of the user updating the match.
     * @return The updated match.
     */
    Match updateMatch(long institutionId, long teamId, long matchId, UpdateMatchRequest updateMatchRequest, long requesterId);

    /**
     * Deletes a match.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param matchId The ID of the match to delete.
     * @param requesterId The ID of the user deleting the match.
     */
    void deleteMatch(long institutionId, long teamId, long matchId, long requesterId);
}
