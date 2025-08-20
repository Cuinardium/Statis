package ar.edu.itba.pf.statis.match.exception;

import java.time.LocalDateTime;

public class PastMatchModificationException extends RuntimeException {

    public PastMatchModificationException(long matchId) {
        super("Cannot modify match with id " + matchId + " because it is in the past");
    }

    public PastMatchModificationException(Long matchId, LocalDateTime matchDateTime) {
        super(String.format("Cannot modify match with ID %d because it occurred on %s", matchId, matchDateTime));
    }
}