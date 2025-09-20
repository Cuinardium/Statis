package ar.edu.itba.pf.statis.match.assignment.exception;

/** Exception thrown when attempting to assign more players to a match than the allowed maximum. */
public class MaxAssignedPlayersExceededException extends RuntimeException {
    public MaxAssignedPlayersExceededException(long matchId, long currentCount, long maxAllowed) {
        super(String.format("Cannot assign more than %d players to match with ID %d (current: %d)", maxAllowed, matchId, currentCount));
    }
}
