package ar.edu.itba.pf.statis.match.assignment.exception;

public class PlayerNotAssignedException extends RuntimeException {

    public PlayerNotAssignedException(String message) {
        super(message);
    }

    public PlayerNotAssignedException(Long userId, Long matchId) {
        super(String.format("User with ID %d is not assigned to match with ID %d", userId, matchId));
    }
}
