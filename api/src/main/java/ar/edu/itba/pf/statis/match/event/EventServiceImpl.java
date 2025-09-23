package ar.edu.itba.pf.statis.match.event;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventParticipantRequest;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;
import ar.edu.itba.pf.statis.match.event.dto.EventQuery;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantRole;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantSide;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    private final MatchService matchService;
    private final UserService userService;
    private final AccessControlService accessControlService;

    public EventServiceImpl(
            EventRepository eventRepository,
            MatchService matchService,
            AccessControlService accessControlService,
            UserService userService) {
        this.eventRepository = eventRepository;
        this.matchService = matchService;
        this.userService = userService;
        this.accessControlService = accessControlService;
    }

    @Override
    @Transactional
    public Event createEvent(
            long institutionId,
            long teamId,
            long matchId,
            CreateEventRequest createEventRequest,
            long requesterId) {
        Match match = matchService
                .getMatchById(institutionId, teamId, matchId, requesterId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        Set<EventParticipant> participants = new HashSet<>();
        Event.EventBuilder eventBuilder = Event.builder()
                .match(match)
                .kind(createEventRequest.getKind())
                .clockSeconds(createEventRequest.getClockSeconds())
                .shotResult(createEventRequest.getShotResult())
                .shotZone(createEventRequest.getShotZone())
                .shotConverted(createEventRequest.getShotConverted())
                .sanction(createEventRequest.getSanction())
                .foulType(createEventRequest.getFoulType())
                .turnoverReason(createEventRequest.getTurnoverReason());

        if (createEventRequest.getParticipants() != null) {
            for (CreateEventParticipantRequest p : createEventRequest.getParticipants()) {
                EventParticipant ep = switch (p.getSide()) {
                    case ParticipantSide.OPPONENT ->
                        new EventParticipant(p.getRole(), p.getOpponentShirtNumber());
                    case ParticipantSide.OURS ->
                        buildUserParticipant(matchId, p.getUserId(), p.getRole());
                };

                participants.add(ep);
            }
        }

        Event event = eventBuilder.participants(participants).build();

        // Set event reference in participants
        for (EventParticipant ep : participants) {
            ep.setEvent(event);
        }

        return eventRepository.save(event);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Event> getEventById(
            long institutionId, long teamId, long matchId, long eventId, long requesterId) {
        matchService
                .getMatchById(institutionId, teamId, matchId, requesterId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        return eventRepository.findByIdAndMatchId(eventId, matchId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> findEvents(
            long institutionId,
            long teamId,
            long matchId,
            EventQuery query,
            Pageable pageable,
            long requesterId) {

        matchService
                .getMatchById(institutionId, teamId, matchId, requesterId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        Specification<Event> spec = EventSpecifications.hasMatchId(matchId);

        if (query != null && query.getKind() != null) {
            spec = spec.and(EventSpecifications.hasKind(query.getKind()));
        }

        return eventRepository.findAll(spec, pageable);
    }

    // ================= Private helpers ========================

    private EventParticipant buildUserParticipant(long matchId, Long userId, ParticipantRole role) {

        if (!accessControlService.isAssigned(userId, matchId)) {
            throw new PlayerNotAssignedException(
                    "Participant of event is not assigned to the match");
        }

        User user = userService
                .getUserById(userId, userId)
                .orElseThrow(); // If this happens we are in trouble so why handle it xd

        return new EventParticipant(role, user);
    }
}
