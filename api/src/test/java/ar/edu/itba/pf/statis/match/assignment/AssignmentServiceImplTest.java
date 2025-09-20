package ar.edu.itba.pf.statis.match.assignment;

import static org.junit.jupiter.api.Assertions.*;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignPlayerRequest;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentQuery;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerAlreadyAssignedException;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotTeamMemberException;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.match.exception.PastMatchModificationException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AssignmentServiceImplTest {

    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final Long TEST_TEAM_ID = 2L;
    private static final Long TEST_MATCH_ID = 3L;
    private static final Long TEST_ADMIN_ID = 4L;
    private static final Long TEST_MEMBER_ID = 5L;
    private static final Long TEST_NON_MEMBER_ID = 6L;
    private static final Long TEST_PLAYER_ID = 7L;
    private static final String TEST_OPPONENT = "Test Opponent";
    private static final String TEST_LOCATION = "Test Location";
    private static final LocalDateTime FUTURE_DATETIME = LocalDateTime.now().plusDays(1);
    private static final LocalDateTime PAST_DATETIME = LocalDateTime.now().minusDays(1);
    private static final Long MAX_ASSIGNMENTS = 16L;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private TeamService teamService;

    @Mock
    private AccessControlService accessControlService;

    @Mock
    private UserService userService;

    @Mock
    private MatchService matchService;

    @InjectMocks
    private AssignmentServiceImpl assignmentService;

    private Team createTestTeam() {
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);
        return new Team("Test Team", institution);
    }

    private Match createTestMatch(LocalDateTime datetime) {
        Team team = createTestTeam();
        Match match = new Match(TEST_OPPONENT, datetime, TEST_LOCATION, team);
        match.setId(TEST_MATCH_ID);
        return match;
    }

    private User createTestUser() {
        User user = new User();
        user.setId(TEST_PLAYER_ID);
        return user;
    }

    // ========== ASSIGN PLAYER TO MATCH ==========

    @Test
    public void assignPlayerToMatch_shouldThrowMaxAssignedPlayersExceededException_whenLimitReached() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(matchService.getMatchById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(accessControlService.isTeamMember(TEST_PLAYER_ID, TEST_TEAM_ID))
                .thenReturn(true);
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(false);
        Mockito.when(assignmentRepository.countByMatchId(TEST_MATCH_ID)).thenReturn(MAX_ASSIGNMENTS);

        assertThrows(
                ar.edu.itba.pf.statis.match.assignment.exception.MaxAssignedPlayersExceededException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_ADMIN_ID));
        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldAllowAssignment_whenBelowLimit() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        User player = createTestUser();
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(matchService.getMatchById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(accessControlService.isTeamMember(TEST_PLAYER_ID, TEST_TEAM_ID))
                .thenReturn(true);
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(false);
        Mockito.when(assignmentRepository.countByMatchId(TEST_MATCH_ID)).thenReturn(15L);
        Mockito.when(userService.getUserById(TEST_PLAYER_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(player));
        Mockito.when(assignmentRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        Assignment result = assignmentService.assignPlayerToMatch(
                TEST_INSTITUTION_ID,
                TEST_TEAM_ID,
                TEST_MATCH_ID,
                request,
                TEST_ADMIN_ID);

        assertNotNull(result);
        assertEquals(match, result.getMatch());
        assertEquals(player, result.getUser());
        assertEquals(TEST_MATCH_ID, result.getId().getMatchId());
        assertEquals(TEST_PLAYER_ID, result.getId().getUserId());
    }

    @Test
    public void assignPlayerToMatch_shouldThrowTeamNotFoundException_whenUserNotMember() {
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_NON_MEMBER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                TeamNotFoundException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_NON_MEMBER_ID));

        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldThrowNotInstitutionAdminException_whenUserNotAdmin() {
        Team team = createTestTeam();
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_MEMBER_ID, TEST_INSTITUTION_ID))
                .thenReturn(false);

        assertThrows(
                NotInstitutionAdminException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_MEMBER_ID));

        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        Team team = createTestTeam();
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                MatchNotFoundException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldThrowPastMatchModificationException_whenMatchInPast() {
        Team team = createTestTeam();
        Match pastMatch = createTestMatch(PAST_DATETIME);
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(pastMatch));

        assertThrows(
                PastMatchModificationException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldThrowPlayerNotTeamMemberException_whenPlayerNotTeamMember() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(accessControlService.isTeamMember(TEST_PLAYER_ID, TEST_TEAM_ID))
                .thenReturn(false);

        assertThrows(
                PlayerNotTeamMemberException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldThrowPlayerAlreadyAssignedException_whenPlayerAlreadyAssigned() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(accessControlService.isTeamMember(TEST_PLAYER_ID, TEST_TEAM_ID))
                .thenReturn(true);
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(true);

        assertThrows(
                PlayerAlreadyAssignedException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldThrowUserNotFoundException_whenPlayerNotFound() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(accessControlService.isTeamMember(TEST_PLAYER_ID, TEST_TEAM_ID))
                .thenReturn(true);
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(false);
        Mockito.when(userService.getUserById(TEST_PLAYER_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> assignmentService.assignPlayerToMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        request,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void assignPlayerToMatch_shouldCreateAssignment_whenValidRequest() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        User player = createTestUser();
        AssignPlayerRequest request = new AssignPlayerRequest(TEST_PLAYER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(accessControlService.isTeamMember(TEST_PLAYER_ID, TEST_TEAM_ID))
                .thenReturn(true);
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(false);
        Mockito.when(userService.getUserById(TEST_PLAYER_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(player));
        Mockito.when(assignmentRepository.save(Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Assignment result = assignmentService.assignPlayerToMatch(
                TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, request, TEST_ADMIN_ID);

        assertNotNull(result);
        assertEquals(match, result.getMatch());
        assertEquals(player, result.getUser());
        assertEquals(TEST_MATCH_ID, result.getId().getMatchId());
        assertEquals(TEST_PLAYER_ID, result.getId().getUserId());
    }

    // ========== REMOVE PLAYER FROM MATCH ==========

    @Test
    public void removePlayerFromMatch_shouldThrowTeamNotFoundException_whenUserNotMember() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_NON_MEMBER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                TeamNotFoundException.class,
                () -> assignmentService.removePlayerFromMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        TEST_PLAYER_ID,
                        TEST_NON_MEMBER_ID));

        Mockito.verify(assignmentRepository, Mockito.never())
                .deleteByMatchIdAndUserId(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    public void removePlayerFromMatch_shouldThrowNotInstitutionAdminException_whenUserNotAdmin() {
        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_MEMBER_ID, TEST_INSTITUTION_ID))
                .thenReturn(false);

        assertThrows(
                NotInstitutionAdminException.class,
                () -> assignmentService.removePlayerFromMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        TEST_PLAYER_ID,
                        TEST_MEMBER_ID));

        Mockito.verify(assignmentRepository, Mockito.never())
                .deleteByMatchIdAndUserId(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    public void removePlayerFromMatch_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        Team team = createTestTeam();

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                MatchNotFoundException.class,
                () -> assignmentService.removePlayerFromMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        TEST_PLAYER_ID,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never())
                .deleteByMatchIdAndUserId(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    public void removePlayerFromMatch_shouldThrowPastMatchModificationException_whenMatchInPast() {
        Team team = createTestTeam();
        Match pastMatch = createTestMatch(PAST_DATETIME);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(pastMatch));

        assertThrows(
                PastMatchModificationException.class,
                () -> assignmentService.removePlayerFromMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        TEST_PLAYER_ID,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never())
                .deleteByMatchIdAndUserId(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    public void removePlayerFromMatch_shouldThrowPlayerNotAssignedException_whenPlayerNotAssigned() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(false);

        assertThrows(
                PlayerNotAssignedException.class,
                () -> assignmentService.removePlayerFromMatch(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        TEST_PLAYER_ID,
                        TEST_ADMIN_ID));

        Mockito.verify(assignmentRepository, Mockito.never())
                .deleteByMatchIdAndUserId(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    public void removePlayerFromMatch_shouldRemoveAssignment_whenValidRequest() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(true);

        assignmentService.removePlayerFromMatch(
                TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_PLAYER_ID, TEST_ADMIN_ID);

        Mockito.verify(assignmentRepository)
                .deleteByMatchIdAndUserId(TEST_MATCH_ID, TEST_PLAYER_ID);
    }

    // ========== GET MATCH PLAYERS ==========

    @Test
    public void getMatchPlayers_shouldThrowTeamNotFoundException_whenUserNotMember() {
        AssignmentQuery query = new AssignmentQuery();
        Pageable pageable = PageRequest.of(0, 20);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_NON_MEMBER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                TeamNotFoundException.class,
                () -> assignmentService.getMatchPlayers(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        query,
                        pageable,
                        TEST_NON_MEMBER_ID));
    }

    @Test
    public void getMatchPlayers_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        Team team = createTestTeam();
        AssignmentQuery query = new AssignmentQuery();
        Pageable pageable = PageRequest.of(0, 20);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                MatchNotFoundException.class,
                () -> assignmentService.getMatchPlayers(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        query,
                        pageable,
                        TEST_ADMIN_ID));
    }

    @Test
    public void getMatchPlayers_shouldReturnAssignments_whenValidRequest() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        User player = createTestUser();
        AssignmentQuery query = new AssignmentQuery();
        Pageable pageable = PageRequest.of(0, 20);

        AssignmentId assignmentId = new AssignmentId();
        assignmentId.setMatchId(TEST_MATCH_ID);
        assignmentId.setUserId(TEST_PLAYER_ID);

        Assignment assignment = new Assignment();
        assignment.setId(assignmentId);
        assignment.setMatch(match);
        assignment.setUser(player);

        List<Assignment> expectedAssignments = List.of(assignment);
        Page<Assignment> expectedSlice = new PageImpl<>(expectedAssignments);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(
                assignmentRepository.findAll(
                        Mockito.<Specification<Assignment>>any(), Mockito.eq(pageable)))
                .thenReturn(expectedSlice);

        Slice<Assignment> result = assignmentService.getMatchPlayers(
                TEST_INSTITUTION_ID,
                TEST_TEAM_ID,
                TEST_MATCH_ID,
                query,
                pageable,
                TEST_ADMIN_ID);

        assertEquals(expectedSlice, result);
    }

    @Test
    public void getMatchPlayers_shouldReturnFilteredAssignments_whenUserIdProvided() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        User player = createTestUser();
        AssignmentQuery query = new AssignmentQuery(TEST_ADMIN_ID); // Same as requester
        Pageable pageable = PageRequest.of(0, 20);

        AssignmentId assignmentId = new AssignmentId();
        assignmentId.setMatchId(TEST_MATCH_ID);
        assignmentId.setUserId(TEST_ADMIN_ID);

        Assignment assignment = new Assignment();
        assignment.setId(assignmentId);
        assignment.setMatch(match);
        assignment.setUser(player);

        List<Assignment> expectedAssignments = List.of(assignment);
        Page<Assignment> expectedSlice = new PageImpl<>(expectedAssignments);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(
                assignmentRepository.findAll(
                        Mockito.<Specification<Assignment>>any(), Mockito.eq(pageable)))
                .thenReturn(expectedSlice);

        Slice<Assignment> result = assignmentService.getMatchPlayers(
                TEST_INSTITUTION_ID,
                TEST_TEAM_ID,
                TEST_MATCH_ID,
                query,
                pageable,
                TEST_ADMIN_ID);

        assertEquals(expectedSlice, result);
    }

    @Test
    public void getMatchPlayers_shouldReturnEmptySlice_whenNoAssignments() {
        Team team = createTestTeam();
        Match match = createTestMatch(FUTURE_DATETIME);
        AssignmentQuery query = new AssignmentQuery();
        Pageable pageable = PageRequest.of(0, 20);

        List<Assignment> expectedAssignments = List.of();
        Page<Assignment> expectedSlice = new PageImpl<>(expectedAssignments);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(team));
        Mockito.when(
                matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID))
                .thenReturn(Optional.of(match));
        Mockito.when(assignmentRepository.findAll(Mockito.<Specification<Assignment>>any(), Mockito.eq(pageable)))
                .thenReturn(expectedSlice);

        Slice<Assignment> result = assignmentService.getMatchPlayers(
                TEST_INSTITUTION_ID,
                TEST_TEAM_ID,
                TEST_MATCH_ID,
                query,
                pageable,
                TEST_ADMIN_ID);

        assertEquals(expectedSlice, result);
        assertTrue(result.isEmpty());
    }
}
