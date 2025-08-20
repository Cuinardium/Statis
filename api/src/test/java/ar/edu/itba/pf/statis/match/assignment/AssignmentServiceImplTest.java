package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.match.assignment.AssignmentRepository;
import ar.edu.itba.pf.statis.match.assignment.AssignmentStatus;
import ar.edu.itba.pf.statis.match.MatchRepository;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerAlreadyAssignedException;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotTeamMemberException;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.match.exception.PastMatchModificationException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class AssignmentServiceImplTest {

    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final Long TEST_TEAM_ID = 2L;
    private static final Long TEST_MATCH_ID = 3L;
    private static final Long TEST_ADMIN_ID = 4L;
    private static final Long TEST_MEMBER_ID = 5L;
    private static final Long TEST_NON_MEMBER_ID = 6L;
    private static final LocalDateTime FUTURE_DATETIME = LocalDateTime.now().plusDays(1);
    private static final LocalDateTime PAST_DATETIME = LocalDateTime.now().minusDays(1);

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private TeamService teamService;

    @Mock
    private AccessControlService accessControlService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AssignmentServiceImpl assignmentService;

    private Team createTestTeam() {
        ar.edu.itba.pf.statis.institution.Institution institution = new ar.edu.itba.pf.statis.institution.Institution();
        institution.setId(TEST_INSTITUTION_ID);
        return new Team("Test Team", institution);
    }

    private Match createTestMatch(LocalDateTime datetime) {
        Team team = createTestTeam();
        return new Match("Test Opponent", datetime, "Test Location", team);
    }

    // ========== ASSIGN PLAYER TO MATCH ==========

    @Test
    public void assignPlayerToMatch_shouldThrowNotInstitutionAdminException_whenUserNotAdmin() {
        Mockito.when(accessControlService.isAdmin(TEST_MEMBER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        assertThrows(NotInstitutionAdminException.class,
            () -> assignmentService.assignPlayerToMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_MEMBER_ID));
    }

    @Test
    public void assignPlayerToMatch_shouldThrowTeamNotFoundException_whenUserNotMember() {
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.empty());

        assertThrows(TeamNotFoundException.class,
            () -> assignmentService.assignPlayerToMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void assignPlayerToMatch_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        Team team = createTestTeam();
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.empty());

        assertThrows(MatchNotFoundException.class,
            () -> assignmentService.assignPlayerToMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void assignPlayerToMatch_shouldThrowPastMatchModificationException_whenMatchInPast() {
        Match pastMatch = createTestMatch(PAST_DATETIME);
        pastMatch.setId(TEST_MATCH_ID);
        Team team = createTestTeam();

        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(pastMatch));

        assertThrows(PastMatchModificationException.class,
            () -> assignmentService.assignPlayerToMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void assignPlayerToMatch_shouldThrowPlayerNotTeamMemberException_whenPlayerNotTeamMember() {
        Match match = createTestMatch(FUTURE_DATETIME);
        match.setId(TEST_MATCH_ID);
        Team team = createTestTeam();
        User user = new User("sub", "Test User", "test@example.com", LocalDate.now());
        user.setId(100L);

        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));
        Mockito.when(userRepository.findById(100L)).thenReturn(Optional.of(user));

        assertThrows(PlayerNotTeamMemberException.class,
            () -> assignmentService.assignPlayerToMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void assignPlayerToMatch_shouldThrowPlayerAlreadyAssignedException_whenPlayerAlreadyAssigned() {
        Match match = createTestMatch(FUTURE_DATETIME);
        match.setId(TEST_MATCH_ID);
        Team team = createTestTeam();
        User user = new User("sub", "Test User", "test@example.com", LocalDate.now());
        user.setId(100L);

        // Add user as team member
        team.getMembers().add(createTeamMember(team, user));

        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));
        Mockito.when(userRepository.findById(100L)).thenReturn(Optional.of(user));
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, 100L)).thenReturn(true);

        assertThrows(PlayerAlreadyAssignedException.class,
            () -> assignmentService.assignPlayerToMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void assignPlayerToMatch_shouldAssignPlayer_whenValidRequest() {
        Match match = createTestMatch(FUTURE_DATETIME);
        match.setId(TEST_MATCH_ID);
        Team team = createTestTeam();
        User user = new User("sub", "Test User", "test@example.com", LocalDate.now());
        user.setId(100L);

        // Add user as team member
        team.getMembers().add(createTeamMember(team, user));

        Assignment expectedAssignment = new Assignment(match, user);

        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));
        Mockito.when(userRepository.findById(100L)).thenReturn(Optional.of(user));
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, 100L)).thenReturn(false);
        Mockito.when(assignmentRepository.save(Mockito.any(Assignment.class))).thenReturn(expectedAssignment);

        Assignment result = assignmentService.assignPlayerToMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID);

        assertNotNull(result);
        assertEquals(match, result.getMatch());
        assertEquals(user, result.getUser());
    }

    // ========== REMOVE PLAYER FROM MATCH ==========

    @Test
    public void removePlayerFromMatch_shouldThrowNotInstitutionAdminException_whenUserNotAdmin() {
        Mockito.when(accessControlService.isAdmin(TEST_MEMBER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        assertThrows(NotInstitutionAdminException.class,
            () -> assignmentService.removePlayerFromMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_MEMBER_ID));
    }

    @Test
    public void removePlayerFromMatch_shouldThrowTeamNotFoundException_whenUserNotMember() {
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.empty());

        assertThrows(TeamNotFoundException.class,
            () -> assignmentService.removePlayerFromMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void removePlayerFromMatch_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        Team team = createTestTeam();
        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.empty());

        assertThrows(MatchNotFoundException.class,
            () -> assignmentService.removePlayerFromMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void removePlayerFromMatch_shouldThrowPastMatchModificationException_whenMatchInPast() {
        Match pastMatch = createTestMatch(PAST_DATETIME);
        pastMatch.setId(TEST_MATCH_ID);
        Team team = createTestTeam();

        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(pastMatch));

        assertThrows(PastMatchModificationException.class,
            () -> assignmentService.removePlayerFromMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID));
    }

    @Test
    public void removePlayerFromMatch_shouldRemovePlayer_whenValidRequest() {
        Match match = createTestMatch(FUTURE_DATETIME);
        match.setId(TEST_MATCH_ID);
        Team team = createTestTeam();

        Mockito.when(accessControlService.isAdmin(TEST_ADMIN_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(TEST_MATCH_ID, 100L)).thenReturn(true);

        assignmentService.removePlayerFromMatch(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, 100L, TEST_ADMIN_ID);

        Mockito.verify(assignmentRepository).deleteByMatchIdAndUserId(TEST_MATCH_ID, 100L);
    }

    // ========== GET MATCH PLAYERS ==========

    @Test
    public void getMatchPlayers_shouldThrowTeamNotFoundException_whenUserNotMember() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_NON_MEMBER_ID)).thenReturn(Optional.empty());

        assertThrows(TeamNotFoundException.class,
            () -> assignmentService.getMatchPlayers(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_NON_MEMBER_ID));
    }

    @Test
    public void getMatchPlayers_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        Team team = createTestTeam();
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.empty());

        assertThrows(MatchNotFoundException.class,
            () -> assignmentService.getMatchPlayers(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID));
    }

    @Test
    public void getMatchPlayers_shouldReturnPlayers_whenValidRequest() {
        Match match = createTestMatch(FUTURE_DATETIME);
        match.setId(TEST_MATCH_ID);
        Team team = createTestTeam();
        User user = new User("sub", "Test User", "test@example.com", LocalDate.now());
        user.setId(100L);

        Assignment assignment = new Assignment(match, user);
        List<Assignment> expectedAssignments = List.of(assignment);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_ADMIN_ID)).thenReturn(Optional.of(team));
        Mockito.when(matchRepository.findByIdAndTeamId(TEST_MATCH_ID, TEST_TEAM_ID)).thenReturn(Optional.of(match));
        Mockito.when(assignmentRepository.findByMatchIdAndStatus(TEST_MATCH_ID, AssignmentStatus.ACTIVE)).thenReturn(expectedAssignments);

        List<Assignment> result = assignmentService.getMatchPlayers(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_ADMIN_ID);

        assertEquals(expectedAssignments, result);
    }

    // Helper method to create TeamMember
    private ar.edu.itba.pf.statis.team.membership.TeamMember createTeamMember(Team team, User user) {
        ar.edu.itba.pf.statis.team.membership.TeamMember teamMember = new ar.edu.itba.pf.statis.team.membership.TeamMember();
        ar.edu.itba.pf.statis.team.membership.TeamMemberId teamMemberId = new ar.edu.itba.pf.statis.team.membership.TeamMemberId();
        teamMemberId.setTeamId(team.getId());
        teamMemberId.setUserId(user.getId());
        teamMember.setId(teamMemberId);
        teamMember.setTeam(team);
        teamMember.setUser(user);
        return teamMember;
    }
}