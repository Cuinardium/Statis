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
import ar.edu.itba.pf.statis.match.event.exception.EventNotFoundException;
import ar.edu.itba.pf.statis.match.event.factory.EventFactory;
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
        Match match =
                matchService
                        .getMatchById(institutionId, teamId, matchId, requesterId)
                        .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Sin participantes
        Event event = EventFactory.coreFromRequest(createEventRequest, match);

        // Mapeo participantes, (si no hay, la funcion devuelve set vacio)
        Set<EventParticipant> participants =
                mapParticipants(createEventRequest.getParticipants(), event, matchId);
        event.setParticipants(participants);

        return eventRepository.save(event);
    }

    @Override
    @Transactional
    public Event updateEvent(
            long institutionId,
            long teamId,
            long matchId,
            long eventId, 
            CreateEventRequest createEventRequest,
            long requesterId) {
        Match match =
                matchService
                        .getMatchById(institutionId, teamId, matchId, requesterId)
                        .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        if (!eventRepository.existsById(eventId)) {
            throw new EventNotFoundException(matchId, eventId);
        }

        // Sin participantes
        Event event = EventFactory.coreFromRequest(createEventRequest, match);

        // Mapeo participantes, (si no hay, la funcion devuelve set vacio)
        Set<EventParticipant> participants =
                mapParticipants(createEventRequest.getParticipants(), event, matchId);
        event.setParticipants(participants);

        // Id del evento que quiero actualizar
        event.setId(eventId);

        // Update
        return eventRepository.save(event);
    }

    @Override
    @Transactional
    public void deleteEvent(
            long institutionId, long teamId, long matchId, long eventId, long requesterId) {
        matchService
                .getMatchById(institutionId, teamId, matchId, requesterId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        Event event =
                eventRepository
                        .findByIdAndMatchId(eventId, matchId)
                        .orElseThrow(() -> new EventNotFoundException(matchId, eventId));

        eventRepository.delete(event);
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
            throw new PlayerNotAssignedException(userId, matchId);
        }

        User user =
                userService
                        .getUserById(userId, userId)
                        .orElseThrow(); // If this happens we are in trouble so why handle it xd

        return new EventParticipant(role, user);
    }

    private Set<EventParticipant> mapParticipants(
            Set<CreateEventParticipantRequest> in, Event event, long matchId) {

        Set<EventParticipant> out = new HashSet<>();

        if (in == null) {
            return out;
        }

        for (CreateEventParticipantRequest p : in) {
            EventParticipant ep =
                    switch (p.getSide()) {
                        case OPPONENT ->
                                new EventParticipant(p.getRole(), p.getOpponentShirtNumber());
                        case OURS -> buildUserParticipant(matchId, p.getUserId(), p.getRole());
                    };

            ep.setEvent(event); // link bidireccional de ORM
            out.add(ep);
        }

        return out;
    }
}
