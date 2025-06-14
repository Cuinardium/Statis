package ar.edu.itba.pf.statis.team.exception;

/** TeamNotFoundException */
public class TeamNotFoundException extends RuntimeException {

    public TeamNotFoundException(long teamId, long institutionId) {
        super("Team with id " + teamId + " not found in institution with id " + institutionId);
    }
}
