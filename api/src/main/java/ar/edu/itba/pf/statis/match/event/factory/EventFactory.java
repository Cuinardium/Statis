package ar.edu.itba.pf.statis.match.event.factory;

import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.event.Event;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;

public final class EventFactory {
    private EventFactory() {
    }

    // A partir del DTO
    public static Event coreFromRequest(CreateEventRequest req, Match match) {
        return switch (req.getKind()) {
            case SHOT ->
                EventBuilders.shot(match, req.getClockSeconds())
                        .result(req.getShotResult())
                        .zone(req.getShotZone())
                        .converted(req.getShotConverted())
                        .build();

            case SANCTION ->
                EventBuilders.sanction(match, req.getClockSeconds())
                        .type(req.getSanction())
                        .build();

            case FOUL ->
                EventBuilders.foul(match, req.getClockSeconds())
                        .side(req.getSide())
                        .type(req.getFoulType())
                        .build();

            case SUBSTITUTION -> EventBuilders.substitution(match, req.getClockSeconds()).build();

            case TURNOVER ->
                EventBuilders.turnover(match, req.getClockSeconds())
                        .reason(req.getTurnoverReason())
                        .build();

            case TIMEOUT ->
                EventBuilders.timeout(match, req.getClockSeconds()).side(req.getSide()).build();

            case ONE_V_ONE ->
                EventBuilders.oneVOne(match, req.getClockSeconds())
                        .successful(req.getActionSuccessful())
                        .build();

            case BLOCK ->
                EventBuilders.block(match, req.getClockSeconds())
                        .successful(req.getActionSuccessful())
                        .build();

            default -> throw new IllegalArgumentException("Unsupported kind: " + req.getKind());
        };
    }
}
