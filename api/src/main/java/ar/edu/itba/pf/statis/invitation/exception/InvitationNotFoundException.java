
package ar.edu.itba.pf.statis.invitation.exception;

/**
 * InvitationNotFoundException
 */
public class InvitationNotFoundException extends RuntimeException {

    public InvitationNotFoundException(long invitationId) {
        super("Invitation with ID " + invitationId + " not found.");
    }

    
}
