package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;

import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.dto.TeamQuery;
import ar.edu.itba.pf.statis.team.dto.UpdateTeamRequest;
import ar.edu.itba.pf.statis.team.exception.TeamAlreadyExistsException;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.user.exception.NotUserException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Optional;


@ExtendWith(MockitoExtension.class)
public class TeamServiceImplTest {

    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final String TEST_INSTITUTION_NAME = "testInstitutionName";
    private static final Long TEST_TEAM_ID = 2L;
    private static final String TEST_TEAM_NAME = "testTeamName";
    private static final String TEST_TEAM_NAME_2 = "testTeamName2";
    private static final Long TEST_CREATOR_ID = 3L;
    private static final Long TEST_REQUESTER_ID = 4L;
    private static final Long TEST_NON_REQUESTER_ID = 5L;
    private static final Long TEST_USER_ID = 6L;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private InstitutionService institutionService;

    @Mock
    private AccessControlService accessControlService;

    @InjectMocks
    private TeamServiceImpl ts;

    // ========== CREATE TEAM ==========

    @Test
    public void createTeam_shouldThrowInstitutionNotFoundException_whenInstitutionDoesNotExist() {
        // 1. Preconditions
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.empty());
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ts.createTeam(null, TEST_INSTITUTION_ID, TEST_CREATOR_ID));
        Mockito.verify(teamRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createTeam_shouldThrowNotInstitutionAdminException_whenNotAdmin() {
        // 1. Preconditions
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.of(new Institution()));
        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(NotInstitutionAdminException.class, () -> ts.createTeam(null, TEST_INSTITUTION_ID, TEST_CREATOR_ID));
        Mockito.verify(teamRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createTeam_shouldThrowTeamAlreadyExistException_whenTeamAlreadyExists() {
        // 1. Preconditions
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.of(new Institution()));
        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.existsByNameAndInstitutionId(TEST_TEAM_NAME, TEST_INSTITUTION_ID)).thenReturn(true);
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(TeamAlreadyExistsException.class, () -> ts.createTeam(new CreateTeamRequest(TEST_TEAM_NAME), TEST_INSTITUTION_ID, TEST_CREATOR_ID));
        Mockito.verify(teamRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createTeam_shouldCreateTeam() {
        // 1. Preconditions
        Institution institution = new Institution();
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.of(institution));
        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.existsByNameAndInstitutionId(TEST_TEAM_NAME, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(teamRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));
        // 2. Exercise class under test
        Team team = ts.createTeam(new CreateTeamRequest(TEST_TEAM_NAME), TEST_INSTITUTION_ID, TEST_CREATOR_ID);
        // 3. Meaningful assertions
        Assertions.assertEquals(TEST_TEAM_NAME, team.getName());
        Assertions.assertEquals(team.getInstitution(), institution);
    }

    // ========== FIND TEAM BY INSTITUTION ==========

    @Test
    public void findTemByInstitution_shouldThrowInstitutionNotFoundException_whenRequesterIsNotPart () {
        // 1. Preconditions
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ts.findTeamsByInstitution(TEST_INSTITUTION_ID, TEST_REQUESTER_ID, null, null));
    }

    @Test
    public void findTemByInstitution_shouldThrowNotUserException_whenRequesterIdIsNotPartOfTeamQuery() {
        // 1. Preconditions
        TeamQuery teamQuery = new TeamQuery();
        teamQuery.setUserId(TEST_NON_REQUESTER_ID);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(NotUserException.class, () -> ts.findTeamsByInstitution(TEST_INSTITUTION_ID, TEST_REQUESTER_ID, teamQuery, null));
    }

    @Test
    public void findTemByInstitution_shouldFindTeamsByInstitution_whenTeamQueryUserIdIsNull () {
        TeamQuery teamQuery = new TeamQuery();
        teamQuery.setUserId(null);
        ArrayList<Team> teams = new ArrayList<>();
        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        teams.add(new Team(TEST_TEAM_NAME, institution));
        teams.add(new Team(TEST_TEAM_NAME_2, institution));
        Page<Team> expectedSlice = new PageImpl<>(teams);

        Pageable pageable = PageRequest.of(0, 10);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.findAll(Mockito.<Specification<Team>>any(), Mockito.eq(pageable)))
                .thenReturn(expectedSlice);
        Slice<Team> teamSlice = ts.findTeamsByInstitution(TEST_INSTITUTION_ID, TEST_REQUESTER_ID, teamQuery, pageable);

        Assertions.assertEquals(expectedSlice, teamSlice);
    }

    @Test
    public void findTemByInstitution_shouldFindTeamsByInstitution_whenTeamQueryUserIdIsRequesterId() {
        TeamQuery teamQuery = new TeamQuery();
        teamQuery.setUserId(TEST_REQUESTER_ID);
        ArrayList<Team> teams = new ArrayList<>();
        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        teams.add(new Team(TEST_TEAM_NAME, institution));
        teams.add(new Team(TEST_TEAM_NAME_2, institution));
        Page<Team> expectedSlice = new PageImpl<>(teams);

        Pageable pageable = PageRequest.of(0, 10);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.findAll(Mockito.<Specification<Team>>any(), Mockito.eq(pageable)))
                .thenReturn(expectedSlice);
        Slice<Team> teamSlice = ts.findTeamsByInstitution(TEST_INSTITUTION_ID, TEST_REQUESTER_ID, teamQuery, pageable);

        Assertions.assertEquals(expectedSlice, teamSlice);
    }

    // ========== GET TEAM BY ID ==========

    @Test
    public void getTeamById_shouldThrowInstitutionNotFoundException_whenRequesterIsNotMemberOfInstitution() {
        // 1. Preconditions
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ts.getTeamById(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_REQUESTER_ID));
    }

    @Test
    public void getTeamById_shouldFindTeamById () {
        // 1. Preconditions
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        Mockito.when(teamRepository.findById(TEST_TEAM_ID)).thenReturn(Optional.of(new Team(TEST_TEAM_NAME, institution)));

        // 2. Exercise class under test
        Optional<Team> team = ts.getTeamById(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_REQUESTER_ID);

        // 3. Meaningful assertions
        Assertions.assertTrue(team.isPresent());
        Assertions.assertEquals(TEST_TEAM_NAME, team.get().getName());
        Assertions.assertEquals(TEST_INSTITUTION_ID, team.get().getInstitution().getId());
    }

    @Test
    public void getTeamById_shouldReturnEmptyOptional_whenTeamDoesNotBelongToInstitution() {
        // 1. Preconditions
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Institution otherInstitution = new Institution(TEST_INSTITUTION_NAME);
        otherInstitution.setId(TEST_INSTITUTION_ID + 1); // Different institution ID

        Mockito.when(teamRepository.findById(TEST_TEAM_ID))
                .thenReturn(Optional.of(new Team(TEST_TEAM_NAME, otherInstitution)));

        // 2. Exercise class under test
        Optional<Team> team = ts.getTeamById(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_REQUESTER_ID);

        // 3. Meaningful assertions
        Assertions.assertFalse(team.isPresent()); // Should be empty because institution does not match
    }

    // ========== UPDATE TEAM ==========

    @Test
    public void updateTeam_shouldThrowInstitutionNotFound_whenUserNotMember() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class,
                () -> ts.updateTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID, new UpdateTeamRequest()));

        Mockito.verify(teamRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateTeam_shouldThrowNotInstitutionAdmin_whenUserNotAdmin() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class,
                () -> ts.updateTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID, new UpdateTeamRequest()));
        Mockito.verify(teamRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateTeam_shouldThrowTeamNotFound_whenTeamDoesNotExistInInstitution() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.findById(TEST_TEAM_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeamNotFoundException.class,
                () -> ts.updateTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID, new UpdateTeamRequest()));
        Mockito.verify(teamRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateTeam_shouldThrowTeamAlreadyExists_whenTeamNameExists() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        Team team = new Team(TEST_TEAM_NAME, institution);

        Mockito.when(teamRepository.findById(TEST_TEAM_ID)).thenReturn(Optional.of(team));

        UpdateTeamRequest request = new UpdateTeamRequest();
        request.setName(TEST_TEAM_NAME);

        Mockito.when(teamRepository.existsByNameAndInstitutionId(TEST_TEAM_NAME, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(TeamAlreadyExistsException.class,
                () -> ts.updateTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID, request));
        Mockito.verify(teamRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateTeam_shouldUpdateTeam() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        Team team = new Team(TEST_TEAM_NAME, institution);

        Mockito.when(teamRepository.findById(TEST_TEAM_ID)).thenReturn(Optional.of(team));

        UpdateTeamRequest request = new UpdateTeamRequest();
        request.setName("New Team Name");

        Mockito.when(teamRepository.existsByNameAndInstitutionId("New Team Name", TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(teamRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        Team updatedTeam = ts.updateTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID, request);

        Assertions.assertEquals("New Team Name", updatedTeam.getName());
    }

    @Test
    public void updateTeam_shouldReturnSameTeam_whenNoNameProvided() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        Team team = new Team(TEST_TEAM_NAME, institution);

        Mockito.when(teamRepository.findById(TEST_TEAM_ID)).thenReturn(Optional.of(team));
        Mockito.when(teamRepository.save(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateTeamRequest request = new UpdateTeamRequest();
        request.setName(null);

        Team updatedTeam = ts.updateTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID, request);

        Assertions.assertEquals(TEST_TEAM_NAME, updatedTeam.getName());
    }

    // ========== DELETE TEAM ==========

    @Test
    public void deleteTeam_shouldThrowInstitutionNotFound_whenUserNotMemberOnDelete() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class,
                () -> ts.deleteTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID));
        Mockito.verify(teamRepository, Mockito.never()).delete(Mockito.any(Team.class));
    }

    @Test
    public void deleteTeam_shouldThrowNotInstitutionAdmin_whenUserNotAdminOnDelete() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class,
                () -> ts.deleteTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID));
        Mockito.verify(teamRepository, Mockito.never()).delete(Mockito.any(Team.class));

    }

    @Test
    public void deleteTeam_shouldThrowTeamNotFound_whenTeamDoesNotExistOnDelete() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.findById(TEST_TEAM_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(TeamNotFoundException.class,
                () -> ts.deleteTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID));
        Mockito.verify(teamRepository, Mockito.never()).delete(Mockito.any(Team.class));

    }

    @Test
    public void deleteTeam_shouldDeleteTeam() {
        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        Team team = new Team(TEST_TEAM_NAME, institution);

        Mockito.when(teamRepository.findById(TEST_TEAM_ID)).thenReturn(Optional.of(team));

        ts.deleteTeam(TEST_TEAM_ID, TEST_INSTITUTION_ID, TEST_USER_ID);

        // check its executed
        Mockito.verify(teamRepository).delete(team);
    }
}
