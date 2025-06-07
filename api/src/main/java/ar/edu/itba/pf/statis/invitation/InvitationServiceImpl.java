package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.exception.InvitationNotFoundException;
import ar.edu.itba.pf.statis.invitation.exception.NotInviteeException;
import ar.edu.itba.pf.statis.invitation.exception.NotPendingException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.NotUserException;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** InvitationServiceImpl */
@Service
public class InvitationServiceImpl implements InvitationService {

    private final InstitutionService institutionService;
    private final InstitutionMemberService institutionMemberService;
    private final UserService userService;

    private final InvitationRepository invitationRepository;

    public InvitationServiceImpl(
            UserService userService,
            InvitationRepository invitationRepository,
            InstitutionMemberService institutionMemberService,
            InstitutionService institutionService) {
        this.institutionService = institutionService;
        this.institutionMemberService = institutionMemberService;
        this.userService = userService;
        this.invitationRepository = invitationRepository;
    }

    @Override
    @Transactional
    public Invitation createInvitation(CreateInvitationRequest invitationRequest, long creatorId) {

        // Only admins can create invitations
        long institutionId = invitationRequest.getInstitutionId();
        if (!institutionMemberService.isAdmin(creatorId, invitationRequest.getInstitutionId())) {
            throw new NotInstitutionAdminException(institutionId, creatorId);
        }

        // User already in an institution
        String inviteeEmail = invitationRequest.getInviteeEmail();
        User invitee = userService
                .getUserByEmail(inviteeEmail)
                .orElseThrow(() -> new UserNotFoundException(inviteeEmail));

        long inviteeId = invitee.getId();
        if (institutionMemberService.isInAnInstitution(inviteeId)) {
            throw new AlreadyInInstitutionException(inviteeId);
        }

        Institution institution = institutionService
                .getInstitutionById(institutionId, creatorId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        Invitation invitation = new Invitation(invitee, institution, InvitationStatus.PENDING);
        invitation = invitationRepository.save(invitation);

        // TODO: MAIL?

        return invitation;
    }

    @Override
    @Transactional
    public Invitation updateInvitation(
            long invitationId, UpdateInvitationRequest invitationRequest, long requesterId) {

        Invitation invitation = invitationRepository
                .findById(invitationId)
                .orElseThrow(() -> new InvitationNotFoundException(invitationId));

        // Only user can cancel or approve its invitation
        long inviteeId = invitation.getInvitedUser().getId();
        if (requesterId != inviteeId) {
            throw new NotInviteeException(invitationId, requesterId);
        }

        InvitationStatus status = invitation.getStatus();
        InvitationStatus newStatus = invitationRequest.getStatus();

        if (status != InvitationStatus.PENDING) {
            // If the invitation is not pending, it cannot be updated
            throw new NotPendingException(invitationId);
        }

        invitation.setStatus(newStatus);
        invitation = invitationRepository.save(invitation);

        // Add the user to the institution if accepted
        if (newStatus == InvitationStatus.ACCEPTED) {
            long institutionId = invitation.getInstitution().getId();
            institutionMemberService.addMember(inviteeId, institutionId, InstitutionRole.MEMBER);
        }

        // TODO: MAIL?

        return invitation;
    }

    @Override
    @Transactional
    public void deleteInvitation(long invitationId, long deleterId) {

        Invitation invitation = invitationRepository
                .findById(invitationId)
                .orElseThrow(() -> new InvitationNotFoundException(invitationId));

        // Only admin can delete an invitation
        long institutionId = invitation.getInstitution().getId();
        if (!institutionMemberService.isAdmin(deleterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, deleterId);
        }

        invitationRepository.delete(invitation);

        // TODO: MAIL?
    }

    @Override
    public Optional<Invitation> getInvitationById(long invitationId, long requesterId) {
        return invitationRepository
                .findById(invitationId)
                .filter(
                        invitation -> {
                            // Check if the requester is the invitee or an admin of the institution
                            long inviteeId = invitation.getInvitedUser().getId();
                            long institutionId = invitation.getInstitution().getId();
                            return requesterId == inviteeId
                                    || institutionMemberService.isAdmin(requesterId, institutionId);
                        });
    }

    @Override
    public Slice<Invitation> findInvitations(
            InvitationQuery query, long requesterId, Pageable pageable) {
        Specification<Invitation> spec = Specification.where(null);

        if (query.getUserId() != 0) {

            if (requesterId != query.getUserId()) {
                throw new NotUserException(requesterId, query.getUserId());
            }

            spec = spec.and((root, _, cb) -> cb.equal(root.get("userId"), query.getUserId()));
        }

        if (query.getInstitutionId() != 0) {

            if (!institutionMemberService.isAdmin(requesterId, query.getInstitutionId())) {
                throw new NotInstitutionAdminException(query.getInstitutionId(), requesterId);
            }

            spec = spec.and(
                    (root, _, cb) -> cb.equal(root.get("institutionId"), query.getInstitutionId()));
        }

        return invitationRepository.findAll(spec, pageable);
    }
}
