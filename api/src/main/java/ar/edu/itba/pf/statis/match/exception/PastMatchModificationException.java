package ar.edu.itba.pf.statis.match.exception;

public class PastMatchModificationException extends RuntimeException {

    public PastMatchModificationException(long matchId) {
        super("Cannot modify match with id " + matchId + " because it is in the past");
    }
}