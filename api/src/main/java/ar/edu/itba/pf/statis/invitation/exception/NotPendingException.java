
package ar.edu.itba.pf.statis.invitation.exception;

/**
 * NotPendingException
 */
public class NotPendingException extends RuntimeException {
    public NotPendingException(long invitationId) {
        super("Invitation with id " + invitationId + " is not pending.");
    }
}
