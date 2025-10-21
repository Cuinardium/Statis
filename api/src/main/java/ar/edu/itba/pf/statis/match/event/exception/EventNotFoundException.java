
package ar.edu.itba.pf.statis.match.event.exception;

public class EventNotFoundException extends RuntimeException {

    public EventNotFoundException(long matchId, long eventId) {
        super("Event with id " + eventId + " not found in match with id " + matchId);
    }
    
}
