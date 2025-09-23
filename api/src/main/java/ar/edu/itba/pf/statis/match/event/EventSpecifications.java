package ar.edu.itba.pf.statis.match.event;

import org.springframework.data.jpa.domain.Specification;

import ar.edu.itba.pf.statis.match.event.enums.EventKind;

public class EventSpecifications {
    private EventSpecifications() {
    }

    public static Specification<Event> hasMatchId(long matchId) {
        return (root, _, cb) -> cb.equal(root.get("match").get("id"), matchId);
    }

    public static Specification<Event> hasKind(EventKind kind) {
        return (root, _, cb) -> cb.equal(root.get("kind"), kind);
    }
}
