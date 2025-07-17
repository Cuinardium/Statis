package ar.edu.itba.pf.statis.institution.membership;

import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
import ar.edu.itba.pf.statis.user.User;

/** InstitutionMemberService */
public interface InstitutionMemberService {

    /**
     * Retrieves a slice of institution members for a given institution.
     * @param institutionId The ID of the institution.
     * @param pageable The pagination information.
     * @param requesterId The ID of the user making the request.
     * @return A slice of InstitutionMember entities.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the requester is not a member of the institution
     */
    Slice<InstitutionMember> getMembers(long institutionId, Pageable pageable, long requesterId);

    /**
     * Retrieves a specific institution member by institution and user ID.
     * @param institutionId The ID of the institution.
     * @param userId The ID of the user/member.
     * @param requesterId The ID of the user making the request.
     * @return An Optional containing the InstitutionMember if found.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the requester is not a member of the institution
     */
    Optional<InstitutionMember> getMember(long institutionId, long userId, long requesterId);

    /**
     * Updates the role or details of an institution member.
     * @param institutionId The ID of the institution.
     * @param userId The ID of the user/member.
     * @param updateInstitutionMemberRequest The update request data.
     * @param requesterId The ID of the user making the request.
     * @return The updated InstitutionMember entity.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the member or institution does not exist or requester is not a member
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin
     * @throws ar.edu.itba.pf.statis.institution.exception.ForbiddenRoleUpdateException if the role change is not allowed
     * @throws ar.edu.itba.pf.statis.institution.exception.UserInTeamException if the user is in a team and cannot be made admin
     */
    InstitutionMember updateMember(long institutionId, long userId, UpdateInstitutionMemberRequest updateInstitutionMemberRequest, long requesterId);

    /**
     * Deletes a member from an institution.
     * @param institutionId The ID of the institution.
     * @param userId The ID of the user/member to delete.
     * @param requesterId The ID of the user making the request.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the requester is not a member of the institution
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin
     * @throws ar.edu.itba.pf.statis.user.exception.UserNotFoundException if the user to delete is not found
     * @throws ar.edu.itba.pf.statis.institution.exception.ForbiddenMemberDeleteException if the member cannot be deleted due to role restrictions
     * @throws ar.edu.itba.pf.statis.institution.exception.UserInTeamException if the user is in a team and cannot be deleted
     */
    void deleteMember(long institutionId, long userId, long requesterId);

    /**
     * [INTERNAL] Adds a member to an institution. For internal use only.
     * @param institution The Institution entity.
     * @param user The User entity.
     * @param role The role to assign.
     * @throws ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException if the user is already in the institution or any institution
     */
    void addMember(Institution institution, User user, InstitutionRole role);
}
