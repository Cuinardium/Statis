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
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param pageable The pagination information.
     * @param requesterId The ID of the user making the request.
     * @return A slice of TeamMember entities.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist in the institution.
     */
    Slice<TeamMember> getTeamMembers(
            long institutionId, long teamId, Pageable pageable, long requesterId);

    /**
     * Adds a new member to a team within an institution.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param createTeamMemberRequest The data for the new team member.
     * @param requesterId The ID of the user making the request.
     * @return The created TeamMember entity.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.user.exception.UserNotFoundException if the user to add does not exist.
     * @throws ar.edu.itba.pf.statis.team.membership.exception.UserIsNotMemberException if the user to add is an institution admin (cannot be a team member).
     * @throws ar.edu.itba.pf.statis.team.membership.exception.UserAlreadyInTeamException if the user is already a member of the team.
     */
    TeamMember addTeamMember(
            long institutionId, long teamId, CreateTeamMemberRequest createTeamMemberRequest, long requesterId);

    /**
     * Retrieves a specific team member by ID within a team and institution.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param memberId The ID of the team member.
     * @param requesterId The ID of the user making the request.
     * @return An Optional containing the TeamMember if found, or empty if the requester is not a member of the institution.
     */
    Optional<TeamMember> getTeamMember(
            long institutionId, long teamId, long memberId, long requesterId);

    /**
     * Updates a team member within a team and institution.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param memberId The ID of the team member.
     * @param updateTeamMemberRequest The update data for the team member.
     * @param requesterId The ID of the user making the request.
     * @return The updated TeamMember entity.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException if the member does not exist in the team.
     */
    TeamMember updateTeamMember(
            long institutionId,
            long teamId,
            long memberId,
            UpdateTeamMemberRequest updateTeamMemberRequest,
            long requesterId);

    /**
     * Deletes a team member from a team within an institution.
     *
     * @param institutionId The ID of the institution.
     * @param teamId The ID of the team.
     * @param memberId The ID of the team member to delete.
     * @param requesterId The ID of the user making the request.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException if the member does not exist in the team.
     */
    void deleteTeamMember(long institutionId, long teamId, long memberId, long requesterId);
}
