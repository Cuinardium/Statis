package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.dto.TeamQuery;
import ar.edu.itba.pf.statis.team.dto.UpdateTeamRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.Optional;

/** TeamService */
public interface TeamService {

    /**
     * Creates a new team within an institution.
     * @param institutionId The ID of the institution.
     * @param createTeamRequest The team creation data.
     * @param requesterId The ID of the user making the request.
     * @return The created Team entity.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamAlreadyExistsException if a team with the same name exists in the institution.
     */
    Team createTeam(long institutionId, CreateTeamRequest createTeamRequest, long requesterId);

    /**
     * Finds teams within an institution, filtered by query and paginated.
     * @param institutionId The ID of the institution.
     * @param query The filter and search criteria.
     * @param pageable The pagination information.
     * @param requesterId The ID of the user making the request.
     * @return A slice of Team entities.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the requester is not a member of the institution.
     * @throws ar.edu.itba.pf.statis.user.exception.NotUserException if filtering by user and requester is not that user.
     */
    Slice<Team> findTeams(long institutionId, TeamQuery query, Pageable pageable, long requesterId);

    /**
     * Retrieves a team by its ID within an institution.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param requesterId The ID of the user making the request.
     * @return An Optional containing the Team if found, or empty if not found or not accessible.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the requester is not a member of the institution.
     */
    Optional<Team> getTeamById(long institutionId, long teamId, long requesterId);

    /**
     * Updates a team within an institution.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param updateTeamRequest The update data.
     * @param requesterId The ID of the user making the request.
     * @return The updated Team entity.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the requester is not a member of the institution.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamAlreadyExistsException if a team with the same name exists in the institution.
     */
    Team updateTeam(long institutionId, long teamId, UpdateTeamRequest updateTeamRequest, long requesterId);

    /**
     * Deletes a team within an institution.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param requesterId The ID of the user making the request.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the requester is not a member of the institution.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist.
     */
    void deleteTeam(long institutionId, long teamId, long requesterId);
}
