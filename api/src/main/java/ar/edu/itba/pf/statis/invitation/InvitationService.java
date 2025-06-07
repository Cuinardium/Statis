package ar.edu.itba.pf.statis.invitation;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationDto;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;

/** InvitationService */
public interface InvitationService {

    InvitationDto createInvitation(CreateInvitationRequest invitationRequest, long creatorId);

    InvitationDto updateInvitation(long invitationId, UpdateInvitationRequest invitationRequest, long requesterId);

    void deleteInvitation(long invitationId, long deleterId);

    Optional<InvitationDto> getInvitationById(long invitationId, long requesterId);

    List<InvitationDto> findInvitations(InvitationQuery query, long requesterId);
}
