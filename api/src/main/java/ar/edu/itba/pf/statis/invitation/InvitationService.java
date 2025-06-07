package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.Optional;

/** InvitationService */
public interface InvitationService {

    Invitation createInvitation(CreateInvitationRequest invitationRequest, long creatorId);

    Invitation updateInvitation(
            long invitationId, UpdateInvitationRequest invitationRequest, long requesterId);

    void deleteInvitation(long invitationId, long deleterId);

    Optional<Invitation> getInvitationById(long invitationId, long requesterId);

    Slice<Invitation> findInvitations(InvitationQuery query, long requesterId, Pageable pageable);
}
