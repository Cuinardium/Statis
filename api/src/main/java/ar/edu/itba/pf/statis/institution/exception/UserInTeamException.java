
package ar.edu.itba.pf.statis.institution.exception;

/**
 * UserInTeamException
 */
public class UserInTeamException extends RuntimeException {
    public UserInTeamException(long userId) {
        super("User with ID " + userId + " is in team");
    }
}
