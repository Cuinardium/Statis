package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.Optional;

/** InvitationService */
public interface InvitationService {

    /**
     * Creates a new invitation.
     *
     * @param createInvitationRequest The request DTO containing invitation data.
     * @param creatorId The ID of the user creating the invitation.
     * @return The created Invitation entity.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the
     *     creator is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.user.exception.UserNotFoundException if the invitee email does
     *     not correspond to a user.
     * @throws ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException if the
     *     invitee is already in an institution.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the
     *     institution does not exist.
     * @throws ar.edu.itba.pf.statis.invitation.exception.InvitationAlreadyExists if an invitation
     *     for the user and institution already exists.
     */
    Invitation createInvitation(CreateInvitationRequest createInvitationRequest, long creatorId);

    /**
     * Updates an existing invitation.
     *
     * @param invitationId The ID of the invitation to update.
     * @param updateInvitationRequest The request DTO containing updated data.
     * @param requesterId The ID of the user performing the update.
     * @return The updated Invitation entity.
     * @throws ar.edu.itba.pf.statis.invitation.exception.InvitationNotFoundException if the
     *     invitation does not exist.
     * @throws ar.edu.itba.pf.statis.invitation.exception.NotInviteeException if the requester is
     *     not the invitee.
     * @throws ar.edu.itba.pf.statis.invitation.exception.NotPendingException if the invitation is
     *     not pending.
     * @throws ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException if the
     *     invitee is already in an institution when accepting the invitation.
     */
    Invitation updateInvitation(
            long invitationId, UpdateInvitationRequest updateInvitationRequest, long requesterId);

    /**
     * Deletes an invitation.
     *
     * @param invitationId The ID of the invitation to delete.
     * @param requesterId The ID of the user performing the deletion.
     * @throws ar.edu.itba.pf.statis.invitation.exception.InvitationNotFoundException if the
     *     invitation does not exist.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the
     *     requester is not an admin of the institution.
     */
    void deleteInvitation(long invitationId, long requesterId);

    /**
     * Retrieves an invitation by its ID.
     *
     * @param invitationId The ID of the invitation to retrieve.
     * @param requesterId The ID of the user requesting the invitation.
     * @return An Optional containing the Invitation if found and accessible, or empty otherwise.
     */
    Optional<Invitation> getInvitationById(long invitationId, long requesterId);

    /**
     * Finds invitations matching the given query.
     *
     * @param query The query DTO containing filter criteria.
     * @param pageable The pagination information.
     * @param requesterId The ID of the user performing the search.
     * @return A Slice of Invitation entities matching the query.
     * @throws ar.edu.itba.pf.statis.user.exception.NotUserException if filtering by user and
     *     requester is not that user.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if filtering
     *     by institution and requester is not a member.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if filtering
     *     by institution and requester is not an admin.
     */
    Slice<Invitation> findInvitations(InvitationQuery query, Pageable pageable, long requesterId);
}
