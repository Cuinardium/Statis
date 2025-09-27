package ar.edu.itba.pf.statis.match.event;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventParticipantRequest;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;
import ar.edu.itba.pf.statis.match.event.dto.EventQuery;
import ar.edu.itba.pf.statis.match.event.enums.EventKind;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantRole;
import ar.edu.itba.pf.statis.match.event.enums.Sanction;
import ar.edu.itba.pf.statis.match.event.enums.Side;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

@ExtendWith(MockitoExtension.class)
class EventServiceImplTest {
    @Mock private EventRepository eventRepository;
    @Mock private MatchService matchService;
    @Mock private UserService userService;
    @Mock private AccessControlService accessControlService;

    @InjectMocks private EventServiceImpl eventService;

    private final long institutionId = 1L;
    private final long teamId = 2L;
    private final long matchId = 3L;
    private final long eventId = 4L;
    private final long requesterId = 5L;
    private final long userId = 6L;

    private Match match;
    private User user;

    @BeforeEach
    void setUp() {
        match = new Match();
        user = new User();
    }

    // -------------------- createEvent --------------------

    @Test
    void testCreateEvent_success() {
        // Object creations
        CreateEventParticipantRequest participant =
                new CreateEventParticipantRequest(
                        ParticipantRole.PRIMARY, ParticipantSide.OURS, userId, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request =
                new CreateEventRequest(null, 100, null, null, null, null, null, null, participants);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(accessControlService.isAssigned(userId, matchId)).thenReturn(true);
        when(userService.getUserById(userId, userId)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, requesterId);

        // Assertions
        assertNotNull(event);
        assertEquals(1, event.getParticipants().size());
    }

    @Test
    void testCreateEvent_notAdmin_throws() {
        // Object creations
        CreateEventRequest request =
                new CreateEventRequest(null, null, null, null, null, null, null, null, null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                NotInstitutionAdminException.class,
                () ->
                        eventService.createEvent(
                                institutionId, teamId, matchId, request, requesterId));
    }

    @Test
    void testCreateEvent_matchNotFound_throws() {
        // Object creations
        CreateEventRequest request =
                new CreateEventRequest(null, null, null, null, null, null, null, null, null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                MatchNotFoundException.class,
                () ->
                        eventService.createEvent(
                                institutionId, teamId, matchId, request, requesterId));
    }

    @Test
    void testCreateEvent_participantsNull() {
        // Object creations
        CreateEventRequest request =
                new CreateEventRequest(null, null, null, null, null, null, null, null, null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, requesterId);

        // Assertions
        assertNotNull(event);
        assertTrue(event.getParticipants().isEmpty());
    }

    @Test
    void testCreateEvent_participantsEmpty() {
        // Object creations
        CreateEventRequest request =
                new CreateEventRequest(
                        null, null, null, null, null, null, null, null, new HashSet<>());

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, requesterId);

        // Assertions
        assertNotNull(event);
        assertTrue(event.getParticipants().isEmpty());
    }

    @Test
    void testCreateEvent_participantOpponent() {
        // Object creations
        CreateEventParticipantRequest participant =
                new CreateEventParticipantRequest(
                        ParticipantRole.PRIMARY, ParticipantSide.OPPONENT, null, 99);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request =
                new CreateEventRequest(
                        null, null, null, null, null, null, null, null, participants);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, requesterId);

        // Assertions
        assertNotNull(event);
        assertEquals(1, event.getParticipants().size());
        EventParticipant ep = event.getParticipants().iterator().next();
        assertEquals(ParticipantRole.PRIMARY, ep.getRole());
        assertEquals(99, ep.getOpponentShirtNumber());
    }

    @Test
    void testCreateEvent_participantOurs_userNotAssigned_throws() {
        // Object creations
        CreateEventParticipantRequest participant =
                new CreateEventParticipantRequest(
                        ParticipantRole.PRIMARY, ParticipantSide.OURS, userId, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request =
                new CreateEventRequest(
                        null, null, null, null, null, null, null, null, participants);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(accessControlService.isAssigned(userId, matchId)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                PlayerNotAssignedException.class,
                () ->
                        eventService.createEvent(
                                institutionId, teamId, matchId, request, requesterId));
    }

    @Test
    void testCreateEvent_participantOurs_userNotFound_throws() {
        // Object creations
        CreateEventParticipantRequest participant =
                new CreateEventParticipantRequest(
                        ParticipantRole.PRIMARY, ParticipantSide.OURS, userId, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request =
                new CreateEventRequest(
                        null, null, null, null, null, null, null, null, participants);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(accessControlService.isAssigned(userId, matchId)).thenReturn(true);
        when(userService.getUserById(userId, userId)).thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                NoSuchElementException.class,
                () ->
                        eventService.createEvent(
                                institutionId, teamId, matchId, request, requesterId));
    }

    @Test
    void testCreateEvent_multipleParticipants() {
        // Object creations
        CreateEventParticipantRequest ours =
                new CreateEventParticipantRequest(
                        ParticipantRole.PRIMARY, ParticipantSide.OURS, userId, null);
        CreateEventParticipantRequest opp =
                new CreateEventParticipantRequest(
                        ParticipantRole.PRIMARY, ParticipantSide.OPPONENT, null, 99);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(ours);
        participants.add(opp);
        CreateEventRequest request =
                new CreateEventRequest(
                        null, null, null, null, null, null, null, null, participants);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(accessControlService.isAssigned(userId, matchId)).thenReturn(true);
        when(userService.getUserById(userId, userId)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, requesterId);

        // Assertions
        assertNotNull(event);
        assertEquals(2, event.getParticipants().size());
    }

    @Test
    void testCreateEvent_duplicateParticipants() {
        // Object creations
        CreateEventParticipantRequest ours =
                new CreateEventParticipantRequest(
                        ParticipantRole.PRIMARY, ParticipantSide.OURS, userId, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(ours);
        CreateEventRequest request =
                new CreateEventRequest(
                        null, null, null, null, null, null, null, null, participants);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(accessControlService.isAssigned(userId, matchId)).thenReturn(true);
        when(userService.getUserById(userId, userId)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, requesterId);

        // Assertions
        assertNotNull(event);
        assertEquals(1, event.getParticipants().size());
    }

    @Test
    void testCreateEvent_nullFields() {
        // Object creations
        CreateEventRequest request =
                new CreateEventRequest(null, null, null, null, null, null, null, null, null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, requesterId);

        // Assertions
        assertNotNull(event);
    }

    @Test
    void testCreateEvent_repositorySaveFails_throws() {
        // Object creations
        CreateEventRequest request =
                new CreateEventRequest(null, null, null, null, null, null, null, null, null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(requesterId, institutionId)).thenReturn(true);
        when(eventRepository.save(any(Event.class))).thenThrow(new RuntimeException("DB error"));

        // Method tested & Assertions
        assertThrows(
                RuntimeException.class,
                () ->
                        eventService.createEvent(
                                institutionId, teamId, matchId, request, requesterId));
    }

    // -------------------- getEventById --------------------

    @Test
    void testGetEventById_success() {
        // Object creations
        Event event = new Event();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findByIdAndMatchId(eventId, matchId)).thenReturn(Optional.of(event));

        // Method tested
        Optional<Event> result =
                eventService.getEventById(institutionId, teamId, matchId, eventId, requesterId);

        // Assertions
        assertTrue(result.isPresent());
        assertEquals(event, result.get());
    }

    @Test
    void testGetEventById_matchNotFound_throws() {
        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                MatchNotFoundException.class,
                () ->
                        eventService.getEventById(
                                institutionId, teamId, matchId, eventId, requesterId));
    }

    @Test
    void testGetEventById_eventNotFound() {
        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findByIdAndMatchId(eventId, matchId)).thenReturn(Optional.empty());

        // Method tested
        Optional<Event> result =
                eventService.getEventById(institutionId, teamId, matchId, eventId, requesterId);

        // Assertions
        assertFalse(result.isPresent());
    }

    // -------------------- findEvents --------------------

    @Test
    void testFindEvents_success() {
        // Object creations
        Pageable pageable = PageRequest.of(0, 10);
        List<Event> events = List.of(new Event(), new Event());
        EventQuery query = new EventQuery(null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findAll(
                        Mockito.<Specification<Event>>any(), Mockito.any(Pageable.class)))
                .thenReturn(new PageImpl<>(events));

        // Method tested
        Page<Event> result =
                eventService.findEvents(
                        institutionId, teamId, matchId, query, pageable, requesterId);

        // Assertions
        assertEquals(2, result.getContent().size());
    }

    @Test
    void testFindEvents_matchNotFound_throws() {
        // Object creations
        Pageable pageable = PageRequest.of(0, 10);
        EventQuery query = new EventQuery(null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                MatchNotFoundException.class,
                () ->
                        eventService.findEvents(
                                institutionId, teamId, matchId, query, pageable, requesterId));
    }

    @Test
    void testFindEvents_queryNull() {
        // Object creations
        Pageable pageable = PageRequest.of(0, 10);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findAll(
                        Mockito.<Specification<Event>>any(), Mockito.any(Pageable.class)))
                .thenReturn(Page.empty());

        // Method tested
        Page<Event> result =
                eventService.findEvents(
                        institutionId, teamId, matchId, null, pageable, requesterId);

        // Assertions
        assertNotNull(result);
    }

    @Test
    void testFindEvents_queryKindNull() {
        // Object creations
        Pageable pageable = PageRequest.of(0, 10);
        EventQuery query = new EventQuery(null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findAll(
                        Mockito.<Specification<Event>>any(), Mockito.any(Pageable.class)))
                .thenReturn(Page.empty());

        // Method tested
        Page<Event> result =
                eventService.findEvents(
                        institutionId, teamId, matchId, query, pageable, requesterId);

        // Assertions
        assertNotNull(result);
    }

    @Test
    void testFindEvents_queryKindSet() {
        // Object creations
        Pageable pageable = PageRequest.of(0, 10);
        EventQuery query = new EventQuery(EventKind.SHOT);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findAll(
                        Mockito.<Specification<Event>>any(), Mockito.any(Pageable.class)))
                .thenReturn(Page.empty());

        // Method tested
        Page<Event> result =
                eventService.findEvents(
                        institutionId, teamId, matchId, query, pageable, requesterId);

        // Assertions
        assertNotNull(result);
    }

    @Test
    void testFindEvents_noEvents() {
        // Object creations
        Pageable pageable = PageRequest.of(0, 10);
        EventQuery query = new EventQuery(null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findAll(
                        Mockito.<Specification<Event>>any(), Mockito.any(Pageable.class)))
                .thenReturn(Page.empty());

        // Method tested
        Page<Event> result =
                eventService.findEvents(
                        institutionId, teamId, matchId, query, pageable, requesterId);

        // Assertions
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindEvents_paginationEdgeCases() {
        // Object creations
        Pageable pageable = PageRequest.of(1, 1);
        List<Event> events = List.of(new Event());
        EventQuery query = new EventQuery(null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findAll(
                        Mockito.<Specification<Event>>any(), Mockito.any(Pageable.class)))
                .thenReturn(new PageImpl<>(events, pageable, 2));

        // Method tested
        Page<Event> result =
                eventService.findEvents(
                        institutionId, teamId, matchId, query, pageable, requesterId);

        // Assertions
        assertEquals(1, result.getContent().size());
        assertEquals(2, result.getTotalElements());
    }

    @Test
    void testFindEvents_repositoryThrows_throws() {
        // Object creations
        Pageable pageable = PageRequest.of(0, 10);
        EventQuery query = new EventQuery(null);

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findAll(
                        Mockito.<Specification<Event>>any(), Mockito.any(Pageable.class)))
                .thenThrow(new RuntimeException("DB error"));

        // Method tested & Assertions
        assertThrows(
                RuntimeException.class,
                () ->
                        eventService.findEvents(
                                institutionId, teamId, matchId, query, pageable, requesterId));
    }
}
