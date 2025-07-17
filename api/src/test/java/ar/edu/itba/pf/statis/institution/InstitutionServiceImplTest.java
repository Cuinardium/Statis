package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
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

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class InstitutionServiceImplTest {
    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final Long TEST_REQUESTER_ID = 2L;
    private static final Long TEST_CREATOR_ID = 3L;
    private static final String TEST_INSTITUTION_NAME = "testInstitutionName";

    @Mock
    InstitutionRepository institutionRepository;

    @Mock
    AccessControlService accessControlService;

    @Mock
    InstitutionMemberService institutionMemberService;

    @Mock
    UserService userService;

    @InjectMocks
    InstitutionServiceImpl is;

    // ========== GET INSTITUTION BY ID ==========

    @Test
    public void getInstitutionById_shouldReturnEmpty_whenRequesterIsNotMember() {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Optional<Institution> institution = is.getInstitutionById(TEST_INSTITUTION_ID, TEST_REQUESTER_ID);

        Assertions.assertTrue(institution.isEmpty());
    }

    @Test
    public void getInstitutionById_shouldReturnInstitution_whenRequesterIsMember() {
        Institution institution = new Institution();
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionRepository.findById(TEST_INSTITUTION_ID)).thenReturn(Optional.of(institution));

        Optional<Institution> maybeInstitution = is.getInstitutionById(TEST_INSTITUTION_ID, TEST_REQUESTER_ID);

        Assertions.assertTrue(maybeInstitution.isPresent());
        Assertions.assertEquals(institution, maybeInstitution.get());
    }

    // ========== CREATE INSTITUTION ==========

    @Test
    public void createInstitution_shouldThrowUserNotFoundException_whenRequesterIsNotFound() {
        Mockito.when(userService.getUserById(TEST_REQUESTER_ID, TEST_REQUESTER_ID)).thenReturn(Optional.empty());
        
        Assertions.assertThrows(UserNotFoundException.class, () -> is.createInstitution(null, TEST_REQUESTER_ID));
        Mockito.verify(institutionRepository, Mockito.never()).save(Mockito.any(Institution.class));
        Mockito.verify(institutionMemberService, Mockito.never()).addMember(Mockito.any(Institution.class), Mockito.any(User.class), Mockito.any(InstitutionRole.class));
    }

    @Test
    public void createInstitution_shouldThrowAlreadyInInstitutionException_whenTryingToCreateSecondInstitution() {
        User user = new User();
        user.setId(TEST_REQUESTER_ID);
        Mockito.when(userService.getUserById(TEST_REQUESTER_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(user));
        Mockito.when(accessControlService.isInAnInstitution(TEST_REQUESTER_ID)).thenReturn(true);

        Assertions.assertThrows(AlreadyInInstitutionException.class, () -> is.createInstitution(null, TEST_REQUESTER_ID));
        Mockito.verify(institutionRepository, Mockito.never()).save(Mockito.any(Institution.class));
        Mockito.verify(institutionMemberService, Mockito.never()).addMember(Mockito.any(Institution.class), Mockito.any(User.class), Mockito.any(InstitutionRole.class));
    }

    @Test
    public void createInstitution_shouldCreateInstitution() {
        CreateInstitutionRequest request = new CreateInstitutionRequest();
        request.setName(TEST_INSTITUTION_NAME);

        User user = new User();
        user.setId(TEST_REQUESTER_ID);
        Mockito.when(userService.getUserById(TEST_REQUESTER_ID, TEST_REQUESTER_ID)).thenReturn(Optional.of(user));
        Mockito.when(accessControlService.isInAnInstitution(TEST_REQUESTER_ID)).thenReturn(false);
        Mockito.when(institutionRepository.save(Mockito.any(Institution.class))).thenAnswer(i -> i.getArguments()[0]);

        Institution actual = is.createInstitution(request, TEST_REQUESTER_ID);

        Mockito.verify(institutionMemberService).addMember(Mockito.any(Institution.class), Mockito.eq(user), Mockito.eq(InstitutionRole.CREATOR));
        Assertions.assertNotNull(actual);
        Assertions.assertEquals(TEST_INSTITUTION_NAME, actual.getName());
    }

    // ========== UPDATE INSTITUTION ==========

    @Test
    public void updateInstitution_shouldThrowInstitutionNotFoundException_whenInstitutionDoesNotExist() {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionRepository.findById(TEST_INSTITUTION_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> is.updateInstitution(TEST_INSTITUTION_ID, null, TEST_REQUESTER_ID));
        Mockito.verify(institutionRepository, Mockito.never()).save(Mockito.any(Institution.class));
    }

    @Test
    public void updateInstitution_shouldThrowNotInstitutionAdminException_whenRequesterIsNotAdmin() {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionRepository.findById(TEST_INSTITUTION_ID)).thenReturn(Optional.of(new Institution()));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> is.updateInstitution(TEST_INSTITUTION_ID, null, TEST_REQUESTER_ID));
        Mockito.verify(institutionRepository, Mockito.never()).save(Mockito.any(Institution.class));
    }

    @Test
    public void updateInstitution_shouldUpdateInstitution() {
        UpdateInstitutionRequest request = new UpdateInstitutionRequest();
        request.setName(TEST_INSTITUTION_NAME);
        Institution institution = new Institution();

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionRepository.findById(TEST_INSTITUTION_ID)).thenReturn(Optional.of(institution));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionRepository.save(Mockito.any(Institution.class))).thenAnswer(i -> i.getArguments()[0]);

        Institution actual = is.updateInstitution(TEST_INSTITUTION_ID, request, TEST_REQUESTER_ID);

        Assertions.assertEquals(institution, actual);
    }
}
