package ar.edu.itba.pf.statis.team.membership.exception;

/** UserAlreadyInTeamException */
public class UserAlreadyInTeamException extends RuntimeException {

    public UserAlreadyInTeamException(long userId, long teamId) {
        super("User with ID " + userId + " is already a member of team with ID " + teamId);
    }
}
