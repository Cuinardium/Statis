package ar.edu.itba.pf.statis.match.event.factory;

import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.event.Event;
import ar.edu.itba.pf.statis.match.event.EventParticipant;
import ar.edu.itba.pf.statis.match.event.enums.EventKind;
import ar.edu.itba.pf.statis.match.event.enums.FoulType;
import ar.edu.itba.pf.statis.match.event.enums.Sanction;
import ar.edu.itba.pf.statis.match.event.enums.ShotResult;
import ar.edu.itba.pf.statis.match.event.enums.Side;
import ar.edu.itba.pf.statis.match.event.enums.TurnoverReason;
import ar.edu.itba.pf.statis.match.event.enums.Zone;

import java.util.HashSet;
import java.util.Set;

public final class EventBuilders {
    private EventBuilders() {
    }

    public static ShotBuilder shot(Match m, int clock) {
        return new ShotBuilder(base(m, EventKind.SHOT, clock));
    }

    public static SanctionBuilder sanction(Match m, int clock) {
        return new SanctionBuilder(base(m, EventKind.SANCTION, clock));
    }

    public static FoulBuilder foul(Match m, int clock) {
        return new FoulBuilder(base(m, EventKind.FOUL, clock));
    }

    public static SubstitutionBuilder substitution(Match m, int clock) {
        return new SubstitutionBuilder(base(m, EventKind.SUBSTITUTION, clock));
    }

    public static TurnoverBuilder turnover(Match m, int clock) {
        return new TurnoverBuilder(base(m, EventKind.TURNOVER, clock));
    }

    public static SideOnlyBuilder timeout(Match m, int clock) {
        return new SideOnlyBuilder(base(m, EventKind.TIMEOUT, clock));
    }

    public static SideOnlyBuilder throwIn(Match m, int clock) {
        return new SideOnlyBuilder(base(m, EventKind.THROW_IN, clock));
    }

    // ====== Builders ======
    public static final class ShotBuilder {
        private final Event e;

        private ShotBuilder(Event e) {
            this.e = e;
        }

        public ShotBuilder result(ShotResult r) {
            e.setShotResult(r);
            return this;
        }

        public ShotBuilder zone(Zone z) {
            e.setShotZone(z);
            return this;
        }

        public ShotBuilder converted(Boolean c) {
            e.setShotConverted(c);
            return this;
        }

        public ShotBuilder participants(Set<EventParticipant> ps) {
            setPs(e, ps);
            return this;
        }

        public Event build() {
            return e;
        }
    }

    public static final class SanctionBuilder {
        private final Event e;

        private SanctionBuilder(Event e) {
            this.e = e;
        }

        public SanctionBuilder type(Sanction s) {
            e.setSanction(s);
            return this;
        }

        public SanctionBuilder participant(EventParticipant p) {
            setPs(e, Set.of(p));
            return this;
        }

        public Event build() {
            return e;
        }
    }

    public static final class FoulBuilder {
        private final Event e;

        private FoulBuilder(Event e) {
            this.e = e;
        }

        public FoulBuilder type(FoulType t) {
            e.setFoulType(t);
            return this;
        }

        public FoulBuilder participants(Set<EventParticipant> ps) {
            setPs(e, ps);
            return this;
        }

        public Event build() {
            return e;
        }
    }

    public static final class SubstitutionBuilder {
        private final Event e;

        private SubstitutionBuilder(Event e) {
            this.e = e;
        }

        public SubstitutionBuilder participants(EventParticipant a, EventParticipant b) {
            setPs(e, Set.of(a, b));
            return this;
        }

        public Event build() {
            return e;
        }
    }

    public static final class TurnoverBuilder {
        private final Event e;

        private TurnoverBuilder(Event e) {
            this.e = e;
        }

        public TurnoverBuilder reason(TurnoverReason r) {
            e.setTurnoverReason(r);
            return this;
        }

        public TurnoverBuilder participant(EventParticipant p) {
            setPs(e, Set.of(p));
            return this;
        }

        public Event build() {
            return e;
        }
    }

    public static final class SideOnlyBuilder {
        private final Event e;

        private SideOnlyBuilder(Event e) {
            this.e = e;
        }

        public SideOnlyBuilder side(Side s) {
            e.setSide(s);
            return this;
        }

        public Event build() {
            return e;
        }
    }

    // ====== helpers ======
    private static Event base(Match m, EventKind k, int clock) {
        Event e = new Event();
        e.setMatch(m);
        e.setKind(k);
        e.setClockSeconds(clock);
        e.setParticipants(new HashSet<>());
        return e;
    }

    private static void setPs(Event e, Set<EventParticipant> ps) {
        e.getParticipants().clear();
        if (ps != null) {
            for (EventParticipant p : ps) {
                p.setEvent(e);
                e.getParticipants().add(p);
            }
        }
    }
}
