
package ar.edu.itba.pf.statis.team.membership.exception;

/**
 * NotTeamMemberException
 */
public class NotTeamMemberException extends RuntimeException {

    public NotTeamMemberException(long userId, long teamId) {
        super("User with ID " + userId + " is not a member of team with ID " + teamId);
    }

    public NotTeamMemberException(long userId) {
        super("User with ID " + userId + " is not a member of any team");
    }
}
