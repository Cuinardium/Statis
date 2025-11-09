package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.institution.membership.events.UserAddedToInstitutionEvent;
import ar.edu.itba.pf.statis.institution.membership.events.UserRemovedFromInstitutionEvent;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Event listener that handles user additions to and removals from institutions.
 * When a user is added to an institution, this listener cancels all other
 * pending invitations for that user to prevent multiple active invitations.
 * When a user is removed from an institution, this listener deletes the
 * accepted invitation for that institution.
 */
@Component
public class InvitationEventListener {

    private final InvitationRepository invitationRepository;

    public InvitationEventListener(InvitationRepository invitationRepository) {
        this.invitationRepository = invitationRepository;
    }

    /**
     * Handles the event when a user is added to an institution.
     * Cancels all other pending invitations for that user.
     *
     * @param event The event containing user and institution information
     */
    @EventListener
    @Transactional
    public void handleUserAddedToInstitution(UserAddedToInstitutionEvent event) {
        long userId = event.getUserId();
        long institutionId = event.getInstitutionId();

        // Find all pending invitations for this user
        invitationRepository
                .findAllByInvitedUserIdAndStatus(userId, InvitationStatus.PENDING)
                .forEach(
                        pendingInvitation -> {
                            // Only cancel invitations for other institutions
                            // (keep any pending invitation for the same institution if it exists)
                            if (pendingInvitation.getInstitution().getId() != institutionId) {
                                pendingInvitation.setStatus(InvitationStatus.DECLINED);
                                invitationRepository.save(pendingInvitation);
                            }
                        });
    }

    /**
     * Handles the event when a user is removed from an institution.
     * Deletes the accepted invitation for that user and institution.
     *
     * @param event The event containing user and institution information
     */
    @EventListener
    @Transactional
    public void handleUserRemovedFromInstitution(UserRemovedFromInstitutionEvent event) {
        long userId = event.getUserId();
        long institutionId = event.getInstitutionId();

        // Find the accepted invitation for this user and institution
        Optional<Invitation> acceptedInvitation = invitationRepository
                .findByInvitedUserIdAndInstitutionIdAndStatus(userId, institutionId, InvitationStatus.ACCEPTED);

        // Delete the accepted invitation if it exists
        acceptedInvitation.ifPresent(invitation -> invitationRepository.deleteById(invitation.getId()));
    }
}