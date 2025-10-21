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
import ar.edu.itba.pf.statis.match.event.exception.EventNotFoundException;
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
    @Mock
    private EventRepository eventRepository;
    @Mock
    private MatchService matchService;
    @Mock
    private UserService userService;
    @Mock
    private AccessControlService accessControlService;

    @InjectMocks
    private EventServiceImpl eventService;

    private static final long INSTITUTION_ID = 1L;
    private static final long TEAM_ID = 2L;
    private static final long MATCH_ID = 3L;
    private static final long EVENT_ID = 4L;
    private static final long REQUESTER_ID = 5L;
    private static final long USER_ID = 6L;

    private static final CreateEventRequest.CreateEventRequestBuilder REQUEST_WITH_PARTICIPANT = CreateEventRequest
            .builder()
            .clockSeconds(100)
            .kind(EventKind.SANCTION)
            .sanction(Sanction.TWO_MIN);

    private static final CreateEventRequest.CreateEventRequestBuilder REQUEST_NO_PARTICIPANTS = CreateEventRequest
            .builder().clockSeconds(100).kind(EventKind.TIMEOUT).side(Side.OURS);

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
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.createEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(1, event.getParticipants().size());
    }

    @Test
    void testCreateEvent_notAdmin_throws() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                NotInstitutionAdminException.class,
                () -> eventService.createEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID));
    }

    @Test
    void testCreateEvent_matchNotFound_throws() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                MatchNotFoundException.class,
                () -> eventService.createEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID));
    }

    @Test
    void testCreateEvent_participantsNull() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.createEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertTrue(event.getParticipants().isEmpty());
    }

    @Test
    void testCreateEvent_participantsEmpty() {
        // Object creations
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(Collections.emptySet()).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.createEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertTrue(event.getParticipants().isEmpty());
    }

    @Test
    void testCreateEvent_participantOpponent() {
        // Object creations
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(ParticipantRole.PRIMARY,
                Side.OPPONENT, null, 99);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.createEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID);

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
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                PlayerNotAssignedException.class,
                () -> eventService.createEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID));
    }

    @Test
    void testCreateEvent_participantOurs_userNotFound_throws() {
        // Object creations
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                NoSuchElementException.class,
                () -> eventService.createEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID));
    }

    @Test
    void testCreateEvent_multipleParticipants() {
        // Object creations
        CreateEventParticipantRequest ours = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        CreateEventParticipantRequest opp = new CreateEventParticipantRequest(ParticipantRole.PRIMARY, Side.OPPONENT,
                null, 99);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(ours);
        participants.add(opp);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.createEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(2, event.getParticipants().size());
    }

    @Test
    void testCreateEvent_duplicateParticipants() {
        // Object creations
        CreateEventParticipantRequest ours = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(ours);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.createEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(1, event.getParticipants().size());
    }

    @Test
    void testCreateEvent_nullFields() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.createEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
    }

    @Test
    void testCreateEvent_repositorySaveFails_throws() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class))).thenThrow(new RuntimeException("DB error"));

        // Method tested & Assertions
        assertThrows(
                RuntimeException.class,
                () -> eventService.createEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, request, REQUESTER_ID));
    }

    // -------------------- getEventById --------------------

    @Test
    void testGetEventById_success() {
        // Object creations
        Event event = new Event();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));

        // Method tested
        Optional<Event> result = eventService.getEventById(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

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
                () -> eventService.getEventById(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID));
    }

    @Test
    void testGetEventById_eventNotFound() {
        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.empty());

        // Method tested
        Optional<Event> result = eventService.getEventById(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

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
        Page<Event> result = eventService.findEvents(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, query, pageable, REQUESTER_ID);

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
                () -> eventService.findEvents(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, query, pageable, REQUESTER_ID));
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
        Page<Event> result = eventService.findEvents(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, null, pageable, REQUESTER_ID);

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
        Page<Event> result = eventService.findEvents(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, query, pageable, REQUESTER_ID);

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
        Page<Event> result = eventService.findEvents(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, query, pageable, REQUESTER_ID);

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
        Page<Event> result = eventService.findEvents(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, query, pageable, REQUESTER_ID);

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
        Page<Event> result = eventService.findEvents(
                INSTITUTION_ID, TEAM_ID, MATCH_ID, query, pageable, REQUESTER_ID);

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
                () -> eventService.findEvents(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, query, pageable, REQUESTER_ID));
    }

    // -------------------- deleteEvent --------------------

    @Test
    void testDeleteEvent_success() {
        // Object creations
        Event event = new Event();

        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));

        // Method tested
        eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

        // Assertions
        verify(eventRepository, times(1)).delete(event);
        verify(matchService, times(1)).getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID);
        verify(accessControlService, times(1)).isAdmin(REQUESTER_ID, INSTITUTION_ID);
        verify(eventRepository, times(1)).findByIdAndMatchId(EVENT_ID, MATCH_ID);
    }

    @Test
    void testDeleteEvent_matchNotFound_throws() {
        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                MatchNotFoundException.class,
                () -> eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID));

        // Verify no deletion occurs
        verify(eventRepository, never()).delete(any(Event.class));
        verify(accessControlService, never()).isAdmin(anyLong(), anyLong());
        verify(eventRepository, never()).findByIdAndMatchId(anyLong(), anyLong());
    }

    @Test
    void testDeleteEvent_notAdmin_throws() {
        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                NotInstitutionAdminException.class,
                () -> eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID));

        // Verify no deletion occurs
        verify(eventRepository, never()).delete(any(Event.class));
        verify(eventRepository, never()).findByIdAndMatchId(anyLong(), anyLong());
    }

    @Test
    void testDeleteEvent_eventNotFound_throws() {
        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                EventNotFoundException.class,
                () -> eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID));

        // Verify no deletion occurs
        verify(eventRepository, never()).delete(any(Event.class));
    }

    @Test
    void testDeleteEvent_repositoryDeleteThrows_throws() {
        // Object creations
        Event event = new Event();

        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));
        doThrow(new RuntimeException("Database error")).when(eventRepository).delete((Event) any());

        // Method tested & Assertions
        assertThrows(
                RuntimeException.class,
                () -> eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID));

        // Verify all methods were called
        verify(eventRepository, times(1)).delete(event);
        verify(matchService, times(1)).getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID);
        verify(accessControlService, times(1)).isAdmin(REQUESTER_ID, INSTITUTION_ID);
        verify(eventRepository, times(1)).findByIdAndMatchId(EVENT_ID, MATCH_ID);
    }

    @Test
    void testDeleteEvent_complexEventWithParticipants_success() {
        // Object creations
        Event event = new Event();
        EventParticipant participant1 = new EventParticipant();
        participant1.setRole(ParticipantRole.PRIMARY);
        participant1.setSide(Side.OURS);
        participant1.setUser(user);
        
        EventParticipant participant2 = new EventParticipant();
        participant2.setRole(ParticipantRole.SECONDARY);
        participant2.setSide(Side.OPPONENT);
        participant2.setOpponentShirtNumber(10);
        
        Set<EventParticipant> participants = new HashSet<>();
        participants.add(participant1);
        participants.add(participant2);
        event.setParticipants(participants);

        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));

        // Method tested
        eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

        // Assertions
        verify(eventRepository, times(1)).delete(event);
        verify(matchService, times(1)).getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID);
        verify(accessControlService, times(1)).isAdmin(REQUESTER_ID, INSTITUTION_ID);
        verify(eventRepository, times(1)).findByIdAndMatchId(EVENT_ID, MATCH_ID);
        
        // Verify the event had participants
        assertEquals(2, event.getParticipants().size());
        assertTrue(event.getParticipants().contains(participant1));
        assertTrue(event.getParticipants().contains(participant2));
    }

    @Test
    void testDeleteEvent_adminCheckCalledWithCorrectParameters() {
        // Object creations
        Event event = new Event();

        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));

        // Method tested
        eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

        // Verify admin check called with correct parameters
        verify(accessControlService, times(1)).isAdmin(REQUESTER_ID, INSTITUTION_ID);
        verify(accessControlService, times(1)).isAdmin(anyLong(), anyLong());
    }

    @Test
    void testDeleteEvent_matchServiceCalledWithCorrectParameters() {
        // Object creations
        Event event = new Event();

        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));

        // Method tested
        eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

        // Verify match service called with correct parameters
        verify(matchService, times(1)).getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID);
        verify(matchService, times(1)).getMatchById(anyLong(), anyLong(), anyLong(), anyLong());
    }

    @Test
    void testDeleteEvent_eventRepositoryCalledWithCorrectParameters() {
        // Object creations
        Event event = new Event();

        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));

        // Method tested
        eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

        // Verify event repository called with correct parameters
        verify(eventRepository, times(1)).findByIdAndMatchId(EVENT_ID, MATCH_ID);
        verify(eventRepository, times(1)).findByIdAndMatchId(anyLong(), anyLong());
        verify(eventRepository, times(1)).delete(event);
    }

    @Test
    void testDeleteEvent_executionOrder() {
        // Object creations
        Event event = new Event();

        // Mocks with in-order verification
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.findByIdAndMatchId(EVENT_ID, MATCH_ID)).thenReturn(Optional.of(event));

        // Method tested
        eventService.deleteEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, REQUESTER_ID);

        // Verify execution order
        var inOrder = inOrder(matchService, accessControlService, eventRepository);
        
        inOrder.verify(matchService).getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID);
        inOrder.verify(accessControlService).isAdmin(REQUESTER_ID, INSTITUTION_ID);
        inOrder.verify(eventRepository).findByIdAndMatchId(EVENT_ID, MATCH_ID);
        inOrder.verify(eventRepository).delete(event);
    }

    // -------------------- updateEvent --------------------

    @Test
    void testUpdateEvent_success() {
        // Object creations
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertEquals(1, event.getParticipants().size());
        assertEquals(EventKind.SANCTION, event.getKind());
        assertEquals(Sanction.TWO_MIN, event.getSanction());
        assertEquals(100, event.getClockSeconds());
    }

    @Test
    void testUpdateEvent_successWithNoParticipants() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertTrue(event.getParticipants().isEmpty());
        assertEquals(EventKind.TIMEOUT, event.getKind());
        assertEquals(Side.OURS, event.getSide());
        assertEquals(100, event.getClockSeconds());
    }

    @Test
    void testUpdateEvent_successWithOpponentParticipant() {
        // Object creations
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OPPONENT, null, 99);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertEquals(1, event.getParticipants().size());
        EventParticipant ep = event.getParticipants().iterator().next();
        assertEquals(ParticipantRole.PRIMARY, ep.getRole());
        assertEquals(Side.OPPONENT, ep.getSide());
        assertEquals(99, ep.getOpponentShirtNumber());
        assertNull(ep.getUser());
    }

    @Test
    void testUpdateEvent_successWithMultipleParticipants() {
        // Object creations
        CreateEventParticipantRequest ours = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        CreateEventParticipantRequest opp = new CreateEventParticipantRequest(
                ParticipantRole.SECONDARY, Side.OPPONENT, null, 99);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(ours);
        participants.add(opp);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertEquals(2, event.getParticipants().size());
        
        var primaryParticipant = event.getParticipants().stream()
                .filter(p -> p.getRole() == ParticipantRole.PRIMARY)
                .findFirst()
                .orElseThrow();
        assertEquals(Side.OURS, primaryParticipant.getSide());
        assertEquals(user, primaryParticipant.getUser());
        
        var secondaryParticipant = event.getParticipants().stream()
                .filter(p -> p.getRole() == ParticipantRole.SECONDARY)
                .findFirst()
                .orElseThrow();
        assertEquals(Side.OPPONENT, secondaryParticipant.getSide());
        assertEquals(99, secondaryParticipant.getOpponentShirtNumber());
        assertNull(secondaryParticipant.getUser());
    }

    @Test
    void testUpdateEvent_matchNotFound_throws() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                MatchNotFoundException.class,
                () -> eventService.updateEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID));

        // Verify no save occurs
        verify(eventRepository, never()).save(any(Event.class));
        verify(eventRepository, never()).existsById(anyLong());
    }

    @Test
    void testUpdateEvent_notAdmin_throws() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                NotInstitutionAdminException.class,
                () -> eventService.updateEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID));

        // Verify no save occurs
        verify(eventRepository, never()).save(any(Event.class));
        verify(eventRepository, never()).existsById(anyLong());
    }

    @Test
    void testUpdateEvent_eventNotFound_throws() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                EventNotFoundException.class,
                () -> eventService.updateEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID));

        // Verify no save occurs
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void testUpdateEvent_participantUserNotAssigned_throws() {
        // Object creations
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(false);

        // Method tested & Assertions
        assertThrows(
                PlayerNotAssignedException.class,
                () -> eventService.updateEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID));

        // Verify no save occurs
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void testUpdateEvent_participantUserNotFound_throws() {
        // Object creations
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.empty());

        // Method tested & Assertions
        assertThrows(
                NoSuchElementException.class,
                () -> eventService.updateEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID));

        // Verify no save occurs
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void testUpdateEvent_repositorySaveFails_throws() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class))).thenThrow(new RuntimeException("DB error"));

        // Method tested & Assertions
        assertThrows(
                RuntimeException.class,
                () -> eventService.updateEvent(
                        INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID));
    }

    @Test
    void testUpdateEvent_nullParticipants() {
        // Object creations
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(null).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertTrue(event.getParticipants().isEmpty());
    }

    @Test
    void testUpdateEvent_emptyParticipants() {
        // Object creations
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(Collections.emptySet()).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertTrue(event.getParticipants().isEmpty());
    }

    @Test
    void testUpdateEvent_allFieldsSetCorrectly() {
        // Object creations - create a comprehensive request with all possible fields
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        CreateEventRequest request = CreateEventRequest.builder()
                .kind(EventKind.SANCTION)
                .clockSeconds(150)
                .sanction(Sanction.RED)
                .participants(participants)
                .build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertEquals(EventKind.SANCTION, event.getKind());
        assertEquals(150, event.getClockSeconds());
        assertEquals(Sanction.RED, event.getSanction());
        assertEquals(1, event.getParticipants().size());
        assertEquals(match, event.getMatch());
    }

    @Test
    void testUpdateEvent_executionOrder() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks with in-order verification
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class))).thenReturn(new Event());

        // Method tested
        eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Verify execution order
        var inOrder = inOrder(matchService, accessControlService, eventRepository);
        
        inOrder.verify(matchService).getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID);
        inOrder.verify(accessControlService).isAdmin(REQUESTER_ID, INSTITUTION_ID);
        inOrder.verify(eventRepository).existsById(EVENT_ID);
        inOrder.verify(eventRepository).save(any(Event.class));
    }

    @Test
    void testUpdateEvent_servicesCalledWithCorrectParameters() {
        // Object creations
        CreateEventRequest request = REQUEST_NO_PARTICIPANTS.build();

        // Mocks
        when(matchService.getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(eventRepository.save(any(Event.class))).thenReturn(new Event());

        // Method tested
        eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Verify services called with correct parameters
        verify(matchService, times(1)).getMatchById(INSTITUTION_ID, TEAM_ID, MATCH_ID, REQUESTER_ID);
        verify(accessControlService, times(1)).isAdmin(REQUESTER_ID, INSTITUTION_ID);
        verify(eventRepository, times(1)).existsById(EVENT_ID);
        verify(eventRepository, times(1)).save(any(Event.class));
        
        // Verify no additional interactions beyond the specific calls
        verify(matchService, times(1)).getMatchById(anyLong(), anyLong(), anyLong(), anyLong());
        verify(accessControlService, times(1)).isAdmin(anyLong(), anyLong());
        verify(eventRepository, times(1)).existsById(anyLong());
    }

    @Test
    void testUpdateEvent_duplicateParticipants() {
        // Object creations - create request with duplicate participant (same user, same role)
        CreateEventParticipantRequest participant = new CreateEventParticipantRequest(
                ParticipantRole.PRIMARY, Side.OURS, USER_ID, null);
        Set<CreateEventParticipantRequest> participants = new HashSet<>();
        participants.add(participant);
        // Add the same participant again (HashSet will handle deduplication)
        participants.add(participant);
        CreateEventRequest request = REQUEST_WITH_PARTICIPANT.participants(participants).build();

        // Mocks
        when(matchService.getMatchById(anyLong(), anyLong(), anyLong(), anyLong()))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID)).thenReturn(true);
        when(eventRepository.existsById(EVENT_ID)).thenReturn(true);
        when(accessControlService.isAssigned(USER_ID, MATCH_ID)).thenReturn(true);
        when(userService.getUserById(USER_ID, USER_ID)).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Method tested
        Event event = eventService.updateEvent(INSTITUTION_ID, TEAM_ID, MATCH_ID, EVENT_ID, request, REQUESTER_ID);

        // Assertions - should only have one participant due to Set deduplication
        assertNotNull(event);
        assertEquals(EVENT_ID, event.getId());
        assertEquals(1, event.getParticipants().size());
    }
}
