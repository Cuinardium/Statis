package ar.edu.itba.pf.statis.match.assignment.exception;

public class PlayerNotTeamMemberException extends RuntimeException {

    public PlayerNotTeamMemberException(String message) {
        super(message);
    }

    public PlayerNotTeamMemberException(Long userId, Long teamId) {
        super(String.format("User with ID %d is not a member of team with ID %d", userId, teamId));
    }
}