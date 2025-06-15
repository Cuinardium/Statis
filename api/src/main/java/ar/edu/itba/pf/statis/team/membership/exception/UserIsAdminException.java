package ar.edu.itba.pf.statis.team.membership.exception;

/** UserIsAdminException */
public class UserIsAdminException extends RuntimeException {

    public UserIsAdminException(long userId, long institutionId) {
        super(
                "User with ID "
                        + userId
                        + " is an admin of institution with ID "
                        + institutionId
                        + ". Cannot add admins as team members");
    }
}
