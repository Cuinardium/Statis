package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;

import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.exception.TeamAlreadyExistsException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;


@ExtendWith(MockitoExtension.class)
public class TeamServiceImplTest {

    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final String TEST_TEAM_NAME = "testTeamName";
    private static final Long TEST_CREATOR_ID = 2L;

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
    public void shouldThrowInstitutionNotFoundException_whenInstitutionDoesNotExist() {
        // 1. Preconditions
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.empty());
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ts.createTeam(null, TEST_INSTITUTION_ID, TEST_CREATOR_ID));
    }

    @Test
    public void shouldThrowNotInstitutionAdminException_whenNotAdmin() {
        // 1. Preconditions
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.of(new Institution()));
        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(NotInstitutionAdminException.class, () -> ts.createTeam(null, TEST_INSTITUTION_ID, TEST_CREATOR_ID));
    }

    @Test
    public void shouldThrowTeamAlreadyExistException_whenTeamAlreadyExists() {
        // 1. Preconditions
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.of(new Institution()));
        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.existsByNameAndInstitutionId(TEST_TEAM_NAME, TEST_INSTITUTION_ID)).thenReturn(true);
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(TeamAlreadyExistsException.class, () -> ts.createTeam(new CreateTeamRequest(TEST_TEAM_NAME), TEST_INSTITUTION_ID, TEST_CREATOR_ID));
    }

    @Test
    public void shouldCreateTeam() {
        // 1. Preconditions
        Institution institution = new Institution();
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID))
                .thenReturn(Optional.of(institution));
        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(teamRepository.existsByNameAndInstitutionId(TEST_TEAM_NAME, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(teamRepository.save(Mockito.any(Team.class))).thenReturn(new Team(TEST_TEAM_NAME, institution));
        // 2. Exercise class under test
        Team team = ts.createTeam(new CreateTeamRequest(TEST_TEAM_NAME), TEST_INSTITUTION_ID, TEST_CREATOR_ID);
        // 3. Meaningful assertions
        // TODO: test rest of the fields?
        Assertions.assertEquals(TEST_TEAM_NAME, team.getName());
        Assertions.assertEquals(team.getInstitution(), institution);
    }
}
