package ar.edu.itba.pf.statis.match.assignment.exception;

public class PlayerAlreadyAssignedException extends RuntimeException {

    public PlayerAlreadyAssignedException(String message) {
        super(message);
    }

    public PlayerAlreadyAssignedException(Long userId, Long matchId) {
        super(String.format("User with ID %d is already assigned to match with ID %d", userId, matchId));
    }
}