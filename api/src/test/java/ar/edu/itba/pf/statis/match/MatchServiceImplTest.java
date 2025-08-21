package ar.edu.itba.pf.statis.match;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.MatchQuery;
import ar.edu.itba.pf.statis.match.dto.UpdateMatchRequest;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.match.exception.PastMatchModificationException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;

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
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class MatchServiceImplTest {

    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final Long TEST_TEAM_ID = 2L;
    private static final Long TEST_MATCH_ID = 3L;
    private static final Long TEST_ADMIN_ID = 4L;
    private static final Long TEST_MEMBER_ID = 5L;
    private static final Long TEST_NON_MEMBER_ID = 6L;
    private static final String TEST_OPPONENT = "Test Opponent";
    private static final String TEST_LOCATION = "Test Location";
    private static final LocalDateTime FUTURE_DATETIME = LocalDateTime.now().plusDays(1);
    private static final LocalDateTime PAST_DATETIME = LocalDateTime.now().minusDays(1);

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private TeamService teamService;

    @Mock
    private AccessControlService accessControlService;

    @InjectMocks
    private MatchServiceImpl matchService;

    private Team createTestTeam() {
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);
        return new Team("Test Team", institution);
    }

    private Match createTestMatch(LocalDateTime datetime) {
        Team team = createTestTeam();
        return new Match(TEST_OPPONENT, datetime, TEST_LOCATION, team);
    }

    // ========== CREATE MATCH ==========

    @Test
    public void createMatch_shouldThrowNotInstitutionAdminException_whenUserNotAdminButMember() {
        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_MEMBER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        CreateMatchRequest request = new CreateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        assertThrows(NotInstitutionAdminException.class, 
            () -> matchService.createMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, request, TEST_MEMBER_ID));

        Mockito.verify(matchRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createMatch_shouldThrowTeamNotFoundException_whenUserNotMember() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_NON_MEMBER_ID)).thenReturn(Optional.empty());

        CreateMatchRequest request = new CreateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        assertThrows(TeamNotFoundException.class, 
            () -> matchService.createMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, request, TEST_NON_MEMBER_ID));

        Mockito.verify(matchRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createMatch_shouldThrowTeamNotFoundException_whenTeamNotInInstitution() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.empty());

        CreateMatchRequest request = new CreateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        assertThrows(TeamNotFoundException.class, 
            () -> matchService.createMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, request, TEST_ADMIN_ID));

        Mockito.verify(matchRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createMatch_shouldCreateMatch_whenValidRequest() {
        Team team = createTestTeam();
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateMatchRequest request = new CreateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        Match result = matchService.createMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, request, TEST_ADMIN_ID);

        assertNotNull(result);
        assertEquals(TEST_OPPONENT, result.getOpponent());
        assertEquals(FUTURE_DATETIME, result.getDatetime());
        assertEquals(TEST_LOCATION, result.getLocation());
        assertEquals(team, result.getTeam());
    }

    // ========== GET MATCH BY ID ==========

    @Test
    public void getMatchById_shouldThrowTeamNotFoundException_whenUserNotAuthorized() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_NON_MEMBER_ID)).thenReturn(Optional.empty());

        assertThrows(TeamNotFoundException.class, 
            () -> matchService.getMatchById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_NON_MEMBER_ID));
    }

    @Test
    public void getMatchById_shouldReturnEmptyOptional_whenMatchNotFound() {
        Team team = createTestTeam();
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.empty());

        Optional<Match> result = matchService.getMatchById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    public void getMatchById_shouldReturnMatch_whenUserIsAdmin() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));

        Optional<Match> result = matchService.getMatchById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID);

        assertTrue(result.isPresent());
        assertEquals(match, result.get());
    }

    @Test
    public void getMatchById_shouldReturnMatch_whenUserIsTeamMember() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));

        Optional<Match> result = matchService.getMatchById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_MEMBER_ID);

        assertTrue(result.isPresent());
        assertEquals(match, result.get());
    }

    // ========== FIND MATCHES ==========

    @Test
    public void findMatches_shouldReturnMatches_whenNoDateFilter() {
        Team team = createTestTeam();
        List<Match> matches = List.of(createTestMatch(FUTURE_DATETIME));
        Page<Match> matchPage = new PageImpl<>(matches);
        Pageable pageable = PageRequest.of(0, 10);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));

        Mockito.when(matchRepository.findAll(Mockito.<Specification<Match>>any(), Mockito.any(Pageable.class))).thenReturn(matchPage);

        MatchQuery query = new MatchQuery(null);
        Slice<Match> result = matchService.findMatches(TEST_INSTITUTION_ID, TEST_TEAM_ID, query, pageable, TEST_ADMIN_ID);

        assertEquals(matchPage, result);
    }

    @Test
    public void findMatches_shouldReturnMatches_whenDateFilterProvided() {
        Team team = createTestTeam();
        LocalDate filterDate = LocalDate.now();
        List<Match> matches = List.of(createTestMatch(FUTURE_DATETIME));
        Page<Match> matchPage = new PageImpl<>(matches);
        Pageable pageable = PageRequest.of(0, 10);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));

        Mockito.when(matchRepository.findAll(Mockito.<Specification<Match>>any(), Mockito.any(Pageable.class))).thenReturn(matchPage);

        MatchQuery query = new MatchQuery(filterDate);
        Slice<Match> result = matchService.findMatches(TEST_INSTITUTION_ID, TEST_TEAM_ID, query, pageable, TEST_ADMIN_ID);

        assertEquals(matchPage, result);
    }

    // ========== UPDATE MATCH ==========

    @Test
    public void updateMatch_shouldThrowNotInstitutionAdminException_whenUserNotAdminButMember() {
        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_MEMBER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        UpdateMatchRequest request = new UpdateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        assertThrows(NotInstitutionAdminException.class, 
            () -> matchService.updateMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, request, TEST_MEMBER_ID));

        Mockito.verify(matchRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMatch_shouldThrowTeamNotFoundException_whenUserNotMember() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_NON_MEMBER_ID)).thenReturn(Optional.empty());

        UpdateMatchRequest request = new UpdateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        assertThrows(TeamNotFoundException.class, 
            () -> matchService.updateMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, request, TEST_NON_MEMBER_ID));

        Mockito.verify(matchRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMatch_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.empty());

        UpdateMatchRequest request = new UpdateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        assertThrows(MatchNotFoundException.class, 
            () -> matchService.updateMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, request, TEST_ADMIN_ID));

        Mockito.verify(matchRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMatch_shouldThrowPastMatchModificationException_whenMatchInPast() {
        Match pastMatch = createTestMatch(PAST_DATETIME);
        pastMatch.setId(TEST_MATCH_ID);
        
        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(pastMatch));

        UpdateMatchRequest request = new UpdateMatchRequest(TEST_OPPONENT, FUTURE_DATETIME, TEST_LOCATION);

        assertThrows(PastMatchModificationException.class, 
            () -> matchService.updateMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, request, TEST_ADMIN_ID));

        Mockito.verify(matchRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMatch_shouldUpdateMatch_whenValidRequest() {
        Match match = createTestMatch(FUTURE_DATETIME);

        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));
        Mockito.when(matchRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateMatchRequest request = new UpdateMatchRequest("New Opponent", FUTURE_DATETIME.plusHours(1), "New Location");

        Match result = matchService.updateMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, request, TEST_ADMIN_ID);

        assertEquals("New Opponent", result.getOpponent());
        assertEquals(FUTURE_DATETIME.plusHours(1), result.getDatetime());
        assertEquals("New Location", result.getLocation());
    }

    // ========== DELETE MATCH ==========

    @Test
    public void deleteMatch_shouldThrowNotInstitutionAdminException_whenUserNotAdminButMember() {
        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_MEMBER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        assertThrows(NotInstitutionAdminException.class, 
            () -> matchService.deleteMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_MEMBER_ID));

        Mockito.verify(matchRepository, Mockito.never()).delete(Mockito.any(Match.class));
    }

    @Test
    public void deleteMatch_shouldThrowTeamNotFoundException_whenUserNotMember() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID)).thenReturn(Optional.empty());

        assertThrows(TeamNotFoundException.class, 
            () -> matchService.deleteMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_MEMBER_ID));

        Mockito.verify(matchRepository, Mockito.never()).delete(Mockito.any(Match.class));
    }

    @Test
    public void deleteMatch_shouldThrowPastMatchModificationException_whenMatchInPast() {
        Match pastMatch = createTestMatch(PAST_DATETIME);
        pastMatch.setId(TEST_MATCH_ID);

        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(pastMatch));

        assertThrows(PastMatchModificationException.class, 
            () -> matchService.deleteMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID));

        Mockito.verify(matchRepository, Mockito.never()).delete(Mockito.any(Match.class));
    }

    @Test
    public void deleteMatch_shouldDeleteMatch_whenValidRequest() {
        Match match = createTestMatch(FUTURE_DATETIME);

        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));

        matchService.deleteMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID);

        Mockito.verify(matchRepository).delete(Mockito.eq(match));
    }
}
