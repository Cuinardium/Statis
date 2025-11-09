package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.events.UserRemovedFromTeamEvent;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;
import ar.edu.itba.pf.statis.team.membership.exception.UserAlreadyInTeamException;
import ar.edu.itba.pf.statis.team.membership.exception.UserIsNotMemberException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class TeamMemberServiceImplTest {
    private static final Long TEST_TEAM_ID = 1L;
    private static final Long TEST_REQUESTER_ID = 2L;
    private static final Long TEST_INSTITUTION_ID = 3L;
    private static final Long TEST_USER_ID = 5L;
    private static final Integer TEST_USER_SHIRT_NUMBER = 54;
    private static final TeamRole TEST_TEAM_ROLE = TeamRole.PLAYER;

    @Mock
    private TeamMemberRepository teamMemberRepository;
    @Mock
    private AccessControlService accessControlService;
    @Mock
    private TeamService teamService;
    @Mock
    private UserService userService;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @InjectMocks
    private TeamMemberServiceImpl tms;

    // ========== GET TEAM MEMBERS ==========

    @Test
    public void getTeamMembers_shouldThrowTeamNotFoundException_whenTeamIsNotPartOfTheInstitution() {
        Pageable pageable = PageRequest.of(0, 10);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeamNotFoundException.class, () -> tms.getTeamMembers(TEST_INSTITUTION_ID, TEST_TEAM_ID, pageable, TEST_REQUESTER_ID));
    }

    @Test
    public void getTeamMembers_shouldReturnTeamMembers () {
        Pageable pageable = PageRequest.of(0, 10);
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        TeamMember teamMember = new TeamMember();
        TeamMember teamMember2 = new TeamMember();
        Page<TeamMember> expectedPage = new PageImpl<>(List.of(teamMember, teamMember2));

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(teamMemberRepository.findAllByTeamId(TEST_TEAM_ID, pageable)).thenReturn(expectedPage);

        Slice<TeamMember> teamMemberSlice =  tms.getTeamMembers(TEST_INSTITUTION_ID, TEST_TEAM_ID, pageable, TEST_REQUESTER_ID);

        Assertions.assertNotNull(teamMemberSlice);
        Assertions.assertEquals(teamMemberSlice, expectedPage);
    }

    // ========== ADD TEAM MEMBER ========

    @Test
    public void addTeamMembers_shouldThrowTeamNotFoundException_whenTeamIsNotPartOfTheInstitution() {
        CreateTeamMemberRequest createTeamMemberRequest = new CreateTeamMemberRequest();
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeamNotFoundException.class, () -> tms.addTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, createTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void addTeamMembers_shouldThrowNotInstitutionAdminException_whenCreatorIsNotInstitutionAdmin() {
        CreateTeamMemberRequest createTeamMemberRequest = new CreateTeamMemberRequest();
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> tms.addTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, createTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void addTeamMembers_shouldThrowUserNotFoundException_whenUserDoesNotExist() {
        CreateTeamMemberRequest createTeamMemberRequest = new CreateTeamMemberRequest();
        createTeamMemberRequest.setUserId(TEST_USER_ID);
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(userService.getUserById(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> tms.addTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, createTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void addTeamMembers_shouldThrowUserIsAdminException_whenTryingToAddANonMemberToATeam() {
        CreateTeamMemberRequest createTeamMemberRequest = new CreateTeamMemberRequest();
        createTeamMemberRequest.setUserId(TEST_USER_ID);
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        User user = new User();
        user.setId(TEST_USER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(userService.getUserById(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(user));
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(UserIsNotMemberException.class, () -> tms.addTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, createTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void addTeamMembers_shouldThrowUserAlreadyInTeamException_whenTryingToAddAnExistingTeamMember() {
        CreateTeamMemberRequest createTeamMemberRequest = new CreateTeamMemberRequest();
        createTeamMemberRequest.setUserId(TEST_USER_ID);
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        User user = new User();
        user.setId(TEST_USER_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(userService.getUserById(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(user));
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(teamMemberRepository.existsByTeamIdAndUserId(TEST_TEAM_ID, TEST_USER_ID)).thenReturn(true);

        Assertions.assertThrows(UserAlreadyInTeamException.class, () -> tms.addTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, createTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void addTeamMembers_shouldAddMemberToTeam() {
        CreateTeamMemberRequest createTeamMemberRequest = new CreateTeamMemberRequest();
        createTeamMemberRequest.setUserId(TEST_USER_ID);
        createTeamMemberRequest.setShirtNumber(TEST_USER_SHIRT_NUMBER);
        createTeamMemberRequest.setRole(TEST_TEAM_ROLE);
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        User user = new User();
        user.setId(TEST_USER_ID);

        TeamMemberId teamMemberId = new TeamMemberId();
        teamMemberId.setTeamId(TEST_TEAM_ID);
        teamMemberId.setUserId(TEST_USER_ID);

        TeamMember expected = new TeamMember();
        expected.setTeam(team);
        expected.setUser(user);
        expected.setId(teamMemberId);
        expected.setShirtNumber(TEST_USER_SHIRT_NUMBER);
        expected.setTeamRole(TEST_TEAM_ROLE);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(userService.getUserById(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(user));
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(teamMemberRepository.existsByTeamIdAndUserId(TEST_TEAM_ID, TEST_USER_ID)).thenReturn(false);
        Mockito.when(teamMemberRepository.save(Mockito.any())).thenAnswer(i -> i.getArgument(0));
        TeamMember actual = tms.addTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, createTeamMemberRequest, TEST_REQUESTER_ID);

        Assertions.assertNotNull(actual);
        Assertions.assertEquals(expected.getTeam(), actual.getTeam());
        Assertions.assertEquals(expected.getUser(), actual.getUser());
        Assertions.assertEquals(expected.getId().getTeamId(), actual.getId().getTeamId());
        Assertions.assertEquals(expected.getId().getUserId(), actual.getId().getUserId());
        Assertions.assertEquals(expected.getShirtNumber(), actual.getShirtNumber());
        Assertions.assertEquals(expected.getTeamRole(), actual.getTeamRole());
    }

    // ========== GET TEAM MEMBER ==========

    @Test
    public void getTeamMember_shouldReturnEmpty_whenTeamMemberNotFound() {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Optional<TeamMember> maybeTeamMember = tms.getTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, TEST_REQUESTER_ID);

        Assertions.assertTrue(maybeTeamMember.isEmpty());
    }

    @Test
    public void getTeamMember_shouldReturnTeamMember() {
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        team.setInstitution(institution);
        TeamMember expected = new TeamMember();
        expected.setTeam(team);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamMemberRepository.findByTeamIdAndUserId(TEST_TEAM_ID, TEST_USER_ID)).thenReturn(Optional.of(expected));

        Optional<TeamMember> maybeTeamMember = tms.getTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, TEST_REQUESTER_ID);

        Assertions.assertTrue(maybeTeamMember.isPresent());
        Assertions.assertEquals(expected, maybeTeamMember.get());
    }

    // ========== UPDATE TEAM MEMBER ==========

    @Test
    public void updateTeamMember_shouldThrowTeamNotFoundException_whenTeamForUserAndInstitutionDoesNotExist() {
        UpdateTeamMemberRequest updateTeamMemberRequest = new UpdateTeamMemberRequest();
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeamNotFoundException.class, () -> tms.updateTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, updateTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateTeamMember_shouldThrowTeamNotFoundException_whenRequesterIsNotInstitutionAdmin() {
        UpdateTeamMemberRequest updateTeamMemberRequest = new UpdateTeamMemberRequest();
        Team team = new Team();
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> tms.updateTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, updateTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateTeamMember_shouldThrowNotTeamMemberException_whenUserIsNotPartOfTeam() {
        UpdateTeamMemberRequest updateTeamMemberRequest = new UpdateTeamMemberRequest();
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamMemberRepository.findByTeamIdAndUserId(TEST_TEAM_ID, TEST_USER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(NotTeamMemberException.class, () -> tms.updateTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, updateTeamMemberRequest, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateTeamMember_shouldUpdateTeamMember() {
        UpdateTeamMemberRequest updateTeamMemberRequest = new UpdateTeamMemberRequest();
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        TeamMember expected = new TeamMember();
        expected.setTeam(team);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamMemberRepository.findByTeamIdAndUserId(TEST_TEAM_ID, TEST_USER_ID)).thenReturn(Optional.of(expected));
        Mockito.when(teamMemberRepository.save(expected)).thenAnswer(i -> i.getArgument(0));
        TeamMember actual = tms.updateTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, updateTeamMemberRequest, TEST_REQUESTER_ID);

        Assertions.assertNotNull(actual);
        Assertions.assertEquals(expected.getTeam(), actual.getTeam());
    }

    // ========== DELETE TEAM MEMBER ==========

    @Test
    public void deleteTeamMember_shouldThrowTeamNotFoundException_whenTeamForUserAndInstitutionDoesNotExist() {
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeamNotFoundException.class, () -> tms.deleteTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).delete(Mockito.any(TeamMember.class));
    }

    @Test
    public void deleteTeamMember_shouldThrowTeamNotFoundException_whenRequesterIsNotInstitutionAdmin() {
        Team team = new Team();
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> tms.deleteTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).delete(Mockito.any(TeamMember.class));
    }

    @Test
    public void deleteTeamMember_shouldThrowNotTeamMemberException_whenUserIsNotPartOfTeam() {
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamMemberRepository.findByTeamIdAndUserId(TEST_TEAM_ID, TEST_USER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(NotTeamMemberException.class, () -> tms.deleteTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, TEST_REQUESTER_ID));

        Mockito.verify(teamMemberRepository, Mockito.never()).delete(Mockito.any(TeamMember.class));
    }

    @Test
    public void deleteTeamMember_shouldDeleteTeamMember() {
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        TeamMember teamMember = new TeamMember();
        teamMember.setTeam(team);
        team.setId(TEST_TEAM_ID);

        Mockito.when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(team));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamMemberRepository.findByTeamIdAndUserId(TEST_TEAM_ID, TEST_USER_ID)).thenReturn(Optional.of(teamMember));

        tms.deleteTeamMember(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_USER_ID, TEST_REQUESTER_ID);

        Mockito.verify(teamMemberRepository).delete(teamMember);
        Mockito.verify(eventPublisher).publishEvent(Mockito.any(UserRemovedFromTeamEvent.class));
    }
}
