package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.exception.InvitationAlreadyExists;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Date;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class InvitationServiceImplTest {

    @Mock
    private InstitutionService institutionService;

    @Mock
    private InstitutionMemberService institutionMemberService;

    @Mock
    private AccessControlService accessControlService;

    @Mock
    private UserService userService;

    @Mock
    private InvitationRepository invitationRepository;

    @InjectMocks
    private InvitationServiceImpl is;

    private final Long TEST_INSTITUTION_ID = 1L;
    private final String TEST_INSTITUTION_NAME = "testInstitutionName";
    private final Long TEST_CREATOR_ID = 2L;
    private final String TEST_INVITEE_SUB = "testInviteeSub";
    private final Long TEST_INVITEE_ID = 4L;
    private final LocalDate TEST_INVITEE_BIRTHDATE = LocalDate.now();
    private final String TEST_INVITEE_EMAIL = "testInviteeEmail";
    private final String TEST_INVITEE_NAME = "testInviteeName";


    // ========== CREATE INVITATION ==========


    @Test
    public void shouldThrowNotInstitutionAdminException_whenCreatorIsNotAdmin() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
    }

    @Test
    public void shouldThrowUserNotFoundException_whenInviteeDoesNotExist() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
    }

    @Test
    public void shouldThrowAlreadyInInstitutionException_whenInviteeIsAlreadyInAnInstitution() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.of(invitee));

        Mockito.when(accessControlService.isInAnInstitution(TEST_INVITEE_ID)).thenReturn(true);

        Assertions.assertThrows(AlreadyInInstitutionException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
    }

    @Test
    public void shouldThrowInstitutionNotFoundException_whenInstitutionDoesNotExist() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.of(invitee));

        Mockito.when(accessControlService.isInAnInstitution(TEST_INVITEE_ID)).thenReturn(false);

        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
    }

    @Test
    public void shouldThrowInvitationAlreadyExists_whenInvitationAlreadyExists() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.of(invitee));

        Mockito.when(accessControlService.isInAnInstitution(TEST_INVITEE_ID)).thenReturn(false);

        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID)).thenReturn(Optional.of(institution));

        Mockito.when(invitationRepository.existsByInvitedUserIdAndInstitutionId(TEST_INVITEE_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(InvitationAlreadyExists.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
    }

    @Test
    public void shouldCreateInvitationSuccessfully() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.of(invitee));

        Mockito.when(accessControlService.isInAnInstitution(TEST_INVITEE_ID)).thenReturn(false);

        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID)).thenReturn(Optional.of(institution));

        Mockito.when(invitationRepository.existsByInvitedUserIdAndInstitutionId(TEST_INVITEE_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Invitation expectedInvitation = new Invitation(invitee, institution, InvitationStatus.PENDING);
        Mockito.when(invitationRepository.save(Mockito.any(Invitation.class))).thenReturn(expectedInvitation);

        Invitation createdInvitation = is.createInvitation(request, TEST_CREATOR_ID);

        Assertions.assertEquals(invitee, createdInvitation.getInvitedUser());
        Assertions.assertEquals(institution, createdInvitation.getInstitution());
        Assertions.assertEquals(InvitationStatus.PENDING, createdInvitation.getStatus());
        Mockito.verify(invitationRepository).save(Mockito.any(Invitation.class));
    }

}
