package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.access.AccessControlService;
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
import ar.edu.itba.pf.statis.invitation.exception.InvitationAlreadyExists;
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
    private final AccessControlService accessControlService;
    private final UserService userService;

    private final InvitationRepository invitationRepository;

    public InvitationServiceImpl(
            UserService userService,
            InvitationRepository invitationRepository,
            InstitutionService institutionService,
            AccessControlService accessControlService,
            InstitutionMemberService institutionMemberService) {
        this.institutionService = institutionService;
        this.institutionMemberService = institutionMemberService;
        this.accessControlService = accessControlService;
        this.userService = userService;
        this.invitationRepository = invitationRepository;
    }

    @Override
    @Transactional
    public Invitation createInvitation(CreateInvitationRequest createInvitationRequest, long creatorId) {

        // Only admins can create invitations
        long institutionId = createInvitationRequest.getInstitutionId();
        if (!accessControlService.isAdmin(creatorId, createInvitationRequest.getInstitutionId())) {
            throw new NotInstitutionAdminException(institutionId, creatorId);
        }

        // User already in an institution
        String inviteeEmail = createInvitationRequest.getInviteeEmail();
        User invitee = userService
                .getUserByEmail(inviteeEmail)
                .orElseThrow(() -> UserNotFoundException.byEmail(inviteeEmail));

        long inviteeId = invitee.getId();
        if (accessControlService.isInAnInstitution(inviteeId)) {
            throw new AlreadyInInstitutionException(inviteeId);
        }

        Institution institution = institutionService
                .getInstitutionById(institutionId, creatorId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        if (invitationRepository.existsByInvitedUserIdAndInstitutionId(inviteeId, institutionId)) {
            throw new InvitationAlreadyExists(inviteeId, institutionId);
        }

        Invitation invitation = new Invitation(invitee, institution, InvitationStatus.PENDING);
        invitation = invitationRepository.save(invitation);

        // TODO: MAIL?

        return invitation;
    }

    @Override
    @Transactional
    public Invitation updateInvitation(
            long invitationId, UpdateInvitationRequest updateInvitationRequest, long requesterId) {

        Invitation invitation = invitationRepository
                .findById(invitationId)
                .orElseThrow(() -> new InvitationNotFoundException(invitationId));

        // Only user can cancel or approve its invitation
        User invitee = invitation.getInvitedUser();
        if (requesterId != invitee.getId()) {
            throw new NotInviteeException(invitationId, requesterId);
        }

        InvitationStatus status = invitation.getStatus();
        InvitationStatus newStatus = updateInvitationRequest.getStatus();

        if (status != InvitationStatus.PENDING) {
            // If the invitation is not pending, it cannot be updated
            throw new NotPendingException(invitationId);
        }

        invitation.setStatus(newStatus);
        invitation = invitationRepository.save(invitation);

        // Add the user to the institution if accepted
        if (newStatus == InvitationStatus.ACCEPTED) {
            Institution institution = invitation.getInstitution();
            institutionMemberService.addMember(institution, invitee, InstitutionRole.MEMBER);

            // Cancel all other pending invitations for the user
            invitationRepository
                    .findAllByInvitedUserIdAndStatus(invitee.getId(), InvitationStatus.PENDING)
                    .forEach(
                            pendingInvitation -> {
                                if (pendingInvitation.getId() != invitationId) {
                                    pendingInvitation.setStatus(InvitationStatus.DECLINED);
                                    invitationRepository.save(pendingInvitation);
                                }
                            });
        }

        // TODO: MAIL?

        return invitation;
    }

    @Override
    @Transactional
    public void deleteInvitation(long invitationId, long requesterId) {

        Invitation invitation = invitationRepository
                .findById(invitationId)
                .orElseThrow(() -> new InvitationNotFoundException(invitationId));

        // Only admin can delete an invitation
        long institutionId = invitation.getInstitution().getId();
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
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
                                    || accessControlService.isAdmin(requesterId, institutionId);
                        });
    }

    @Override
    public Slice<Invitation> findInvitations(
            InvitationQuery query, Pageable pageable, long requesterId) {
        Specification<Invitation> spec = Specification.where(null);

        if (query.getUserId() != null) {
            long userId = query.getUserId();

            if (requesterId != userId) {
                throw new NotUserException(requesterId, userId);
            }

            spec = spec.and(InvitationSpecifications.hasUserId(query.getUserId()));
        }

        if (query.getInstitutionId() != null) {
            long institutionId = query.getInstitutionId();

            if (!accessControlService.isMember(requesterId, institutionId)) {
                throw new InstitutionNotFoundException(institutionId);
            }

            if (!accessControlService.isAdmin(requesterId, institutionId)) {
                throw new NotInstitutionAdminException(institutionId, requesterId);
            }

            spec = spec.and(InvitationSpecifications.hasInstitutionId(institutionId));
        }

        return invitationRepository.findAll(spec, pageable);
    }
}
