package ar.edu.itba.pf.statis.team.membership.exception;

/** UserIsNotMemberException */
public class UserIsNotMemberException extends RuntimeException {

    public UserIsNotMemberException(long userId, long institutionId) {
        super(
                "User with ID "
                        + userId
                        + " has a Role different from member in institution with ID "
                        + institutionId
                        + ". Only members can be added to teams");
    }
}
