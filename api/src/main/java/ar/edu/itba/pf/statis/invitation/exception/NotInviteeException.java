
package ar.edu.itba.pf.statis.invitation.exception;

/**
 * NotInviteeException
 */
public class NotInviteeException extends RuntimeException {

    public NotInviteeException(long invitationId, long userId) {
        super("User with ID " + userId + " is not the invitee of invitation with ID " + invitationId);
    }
}
