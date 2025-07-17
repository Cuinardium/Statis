package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;

/**
 * Service interface for managing team members within institutions.
 * All methods require the ID of the user making the request as the last parameter.
 */

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.Optional;

/** TeamMemberService */
public interface TeamMemberService {

    /**
     * Retrieves the members of a team within an institution, paginated.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param pageable The pagination information.
     * @param requesterId The ID of the user making the request.
     * @return A slice of TeamMember entities.
     */
    Slice<TeamMember> getTeamMembers(
            long institutionId, long teamId, Pageable pageable, long requesterId);

    /**
     * Adds a new member to a team within an institution.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param createTeamMemberRequest The data for the new team member.
     * @param requesterId The ID of the user making the request.
     * @return The created TeamMember entity.
     */
    TeamMember addTeamMember(
            long institutionId, long teamId, CreateTeamMemberRequest createTeamMemberRequest, long requesterId);

    /**
     * Retrieves a specific team member by ID within a team and institution.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param memberId The ID of the team member.
     * @param requesterId The ID of the user making the request.
     * @return An Optional containing the TeamMember if found.
     */
    Optional<TeamMember> getTeamMember(
            long institutionId, long teamId, long memberId, long requesterId);

    /**
     * Updates a team member within a team and institution.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param memberId The ID of the team member.
     * @param updateTeamMemberRequest The update data for the team member.
     * @param requesterId The ID of the user making the request.
     * @return The updated TeamMember entity.
     */
    TeamMember updateTeamMember(
            long institutionId,
            long teamId,
            long memberId,
            UpdateTeamMemberRequest updateTeamMemberRequest,
            long requesterId);

    /**
     * Deletes a team member from a team within an institution.
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param memberId The ID of the team member to delete.
     * @param requesterId The ID of the user making the request.
     */
    void deleteTeamMember(long institutionId, long teamId, long memberId, long requesterId);
}
