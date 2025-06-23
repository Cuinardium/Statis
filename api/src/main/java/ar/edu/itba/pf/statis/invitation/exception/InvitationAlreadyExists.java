
package ar.edu.itba.pf.statis.invitation.exception;

/**
 * InvitationAlreadyExists
 */
public class InvitationAlreadyExists extends RuntimeException {

    public InvitationAlreadyExists(long userId, long institutionId) {
        super(
                String.format("User with ID %d already has an invitation for institution with ID %d", userId, institutionId));
    }

    
}
