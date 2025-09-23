package ar.edu.itba.pf.statis.access;

import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberRepository;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.match.assignment.AssignmentRepository;
import ar.edu.itba.pf.statis.team.membership.TeamMemberRepository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class AccessControlServiceImplTest {

    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final Long TEST_USER_ID = 2L;

    @Mock
    private InstitutionMemberRepository institutionMemberRepository;

    @Mock
    private TeamMemberRepository teamMemberRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @InjectMocks
    private AccessControlServiceImpl accessControlServiceImpl;

    @Test
    public void isAdminShouldReturnTrue() {
        Mockito.when(
                institutionMemberRepository.existsByInstitutionIdAndUserIdAndRoleIn(
                        Mockito.eq(TEST_INSTITUTION_ID),
                        Mockito.eq(TEST_USER_ID),
                        Mockito.eq(
                                List.of(InstitutionRole.CREATOR, InstitutionRole.ADMIN))))
                .thenReturn(true);

        boolean result = accessControlServiceImpl.isAdmin(TEST_USER_ID, TEST_INSTITUTION_ID);

        Assertions.assertTrue(result);
    }

    @Test
    public void isMemberShouldReturnTrue() {
        Mockito.when(
                institutionMemberRepository.existsByUserIdAndInstitutionId(
                        TEST_USER_ID, TEST_INSTITUTION_ID))
                .thenReturn(true);

        boolean result = accessControlServiceImpl.isMember(TEST_USER_ID, TEST_INSTITUTION_ID);

        Assertions.assertTrue(result);
    }

    @Test
    public void isCreatorShouldReturnTrue() {
        Mockito.when(
                institutionMemberRepository.existsByInstitutionIdAndUserIdAndRole(
                        TEST_INSTITUTION_ID, TEST_USER_ID, InstitutionRole.CREATOR))
                .thenReturn(true);

        boolean result = accessControlServiceImpl.isCreator(TEST_USER_ID, TEST_INSTITUTION_ID);

        Assertions.assertTrue(result);
    }

    @Test
    public void isInAnInstitutionShouldReturnTrue() {
        Mockito.when(institutionMemberRepository.existsByUserId(TEST_USER_ID)).thenReturn(true);

        boolean result = accessControlServiceImpl.isInAnInstitution(TEST_USER_ID);

        Assertions.assertTrue(result);
    }

    @Test
    public void isSharesAnInstitutionShouldReturnTrue() {
        Mockito.when(
                institutionMemberRepository.existsSharedInstitution(
                        TEST_USER_ID, TEST_USER_ID + 1))
                .thenReturn(true);

        boolean result = accessControlServiceImpl.sharesInstitution(TEST_USER_ID, TEST_USER_ID + 1);

        Assertions.assertTrue(result);
    }

    @Test
    public void isInATeamShouldReturnTrue() {
        Mockito.when(teamMemberRepository.existsByUserId(TEST_USER_ID)).thenReturn(true);

        boolean result = accessControlServiceImpl.isInATeam(TEST_USER_ID);

        Assertions.assertTrue(result);
    }

    @Test
    public void isTeamMemberShouldReturnTrue() {
        long testTeamId = 10L;
        Mockito.when(teamMemberRepository.existsByTeamIdAndUserId(testTeamId, TEST_USER_ID))
                .thenReturn(true);

        boolean result = accessControlServiceImpl.isTeamMember(TEST_USER_ID, testTeamId);

        Assertions.assertTrue(result);
    }

    @Test
    public void isTeamMemberShouldReturnFalse() {
        long testTeamId = 10L;
        Mockito.when(teamMemberRepository.existsByTeamIdAndUserId(testTeamId, TEST_USER_ID))
                .thenReturn(false);

        boolean result = accessControlServiceImpl.isTeamMember(TEST_USER_ID, testTeamId);

        Assertions.assertFalse(result);
    }

    @Test
    public void isTeamMemberShouldReturnFalseForInvalidIds() {
        long invalidTeamId = -1L;
        long invalidUserId = -1L;
        Mockito.when(teamMemberRepository.existsByTeamIdAndUserId(invalidTeamId, invalidUserId))
                .thenReturn(false);

        boolean result = accessControlServiceImpl.isTeamMember(invalidUserId, invalidTeamId);

        Assertions.assertFalse(result);
    }

    @Test
    public void isAssignedShouldReturnTrue() {
        long testMatchId = 10L;
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(testMatchId, TEST_USER_ID))
                .thenReturn(true);

        boolean result = accessControlServiceImpl.isAssigned(TEST_USER_ID, testMatchId);

        Assertions.assertTrue(result);
    }

    @Test
    public void isAssignedShouldReturnFalse() {
        long testMatchId = 10L;
        Mockito.when(assignmentRepository.existsByMatchIdAndUserId(testMatchId, TEST_USER_ID))
                .thenReturn(false);

        boolean result = accessControlServiceImpl.isAssigned(TEST_USER_ID, testMatchId);

        Assertions.assertFalse(result);
    }
}
