package ar.edu.itba.pf.statis.match.exception;

public class MatchNotFoundException extends RuntimeException {

    public MatchNotFoundException(long matchId, long teamId) {
        super("Match with id " + matchId + " not found in team with id " + teamId);
    }
}