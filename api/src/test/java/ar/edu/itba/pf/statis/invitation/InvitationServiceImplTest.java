package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.exception.InvitationAlreadyExists;
import ar.edu.itba.pf.statis.invitation.exception.InvitationNotFoundException;
import ar.edu.itba.pf.statis.invitation.exception.NotInviteeException;
import ar.edu.itba.pf.statis.invitation.exception.NotPendingException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.NotUserException;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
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
    private final Long TEST_REQUESTER_ID = 5L;
    private final Long TEST_INVITATION_ID = 6L;
    private final Long TEST_DELETER_ID = 7L;


    // ========== CREATE INVITATION ==========


    @Test
    public void createInvitation_shouldThrowNotInstitutionAdminException_whenCreatorIsNotAdmin() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createInvitation_shouldThrowUserNotFoundException_whenInviteeDoesNotExist() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createInvitation_shouldThrowAlreadyInInstitutionException_whenInviteeIsAlreadyInAnInstitution() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.of(invitee));

        Mockito.when(accessControlService.isInAnInstitution(TEST_INVITEE_ID)).thenReturn(true);

        Assertions.assertThrows(AlreadyInInstitutionException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createInvitation_shouldThrowInstitutionNotFoundException_whenInstitutionDoesNotExist() {
        CreateInvitationRequest request = new CreateInvitationRequest(TEST_INVITEE_EMAIL, TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isAdmin(TEST_CREATOR_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        Mockito.when(userService.getUserByEmail(TEST_INVITEE_EMAIL)).thenReturn(Optional.of(invitee));

        Mockito.when(accessControlService.isInAnInstitution(TEST_INVITEE_ID)).thenReturn(false);

        Mockito.when(institutionService.getInstitutionById(TEST_INSTITUTION_ID, TEST_CREATOR_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> is.createInvitation(request, TEST_CREATOR_ID));
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createInvitation_shouldThrowInvitationAlreadyExists_whenInvitationAlreadyExists() {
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
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createInvitation_shouldCreateInvitation() {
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

    // ========== UPDATE INVITATION ==========

    @Test
    public void updateInvitation_shouldThrowInvitationNotFoundException_whenInvitationDoesNotExist() {
        UpdateInvitationRequest request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(InvitationNotFoundException.class, () -> is.updateInvitation(TEST_INVITATION_ID, request, TEST_INVITEE_ID));
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateInvitation_shouldThrowNotInviteeException_whenRequesterIsNotInvitee() {
        UpdateInvitationRequest request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);

        Invitation invitation = new Invitation();
        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        invitation.setInvitedUser(invitee);
        invitation.setStatus(InvitationStatus.PENDING);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));

        Assertions.assertThrows(NotInviteeException.class, () -> is.updateInvitation(TEST_INVITATION_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateInvitation_shouldThrowNotPendingException_whenInvitationIsNotPending() {
        UpdateInvitationRequest request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);

        Invitation invitation = new Invitation();
        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        invitation.setInvitedUser(invitee);
        invitation.setStatus(InvitationStatus.ACCEPTED); // Already accepted, not pending

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));

        Assertions.assertThrows(NotPendingException.class, () -> is.updateInvitation(TEST_INVITATION_ID, request, TEST_INVITEE_ID));
        Mockito.verify(invitationRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateInvitation_shouldDeclineInvitationSuccessfully() {
        UpdateInvitationRequest request = new UpdateInvitationRequest(InvitationStatus.DECLINED);

        Invitation invitation = new Invitation();
        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        invitation.setId(TEST_INVITATION_ID);
        invitation.setInvitedUser(invitee);
        invitation.setStatus(InvitationStatus.PENDING);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));
        Mockito.when(invitationRepository.save(Mockito.any(Invitation.class))).thenAnswer(i -> i.getArgument(0));

        Invitation updatedInvitation = is.updateInvitation(TEST_INVITATION_ID, request, TEST_INVITEE_ID);

        Assertions.assertEquals(InvitationStatus.DECLINED, updatedInvitation.getStatus());
        Mockito.verify(invitationRepository).save(invitation);
    }

    @Test
    public void updateInvitation_shouldAcceptInvitationAndDeclineOthers() {
        UpdateInvitationRequest request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);

        // Current invitation to accept
        Invitation invitation = new Invitation();
        User invitee = new User(TEST_INVITEE_SUB, TEST_INVITEE_NAME, TEST_INVITEE_EMAIL, TEST_INVITEE_BIRTHDATE);
        invitee.setId(TEST_INVITEE_ID);
        Institution institution = new Institution(TEST_INSTITUTION_NAME);
        institution.setId(TEST_INSTITUTION_ID);
        invitation.setId(TEST_INVITATION_ID);
        invitation.setInvitedUser(invitee);
        invitation.setInstitution(institution);
        invitation.setStatus(InvitationStatus.PENDING);

        // Another pending invitation to decline
        Invitation otherInvitation = new Invitation();
        otherInvitation.setId(2L);
        otherInvitation.setInvitedUser(invitee);
        otherInvitation.setInstitution(new Institution("Other Institution"));
        otherInvitation.setStatus(InvitationStatus.PENDING);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));
        Mockito.when(invitationRepository.save(Mockito.any(Invitation.class))).thenAnswer(i -> i.getArgument(0));
        Mockito.when(invitationRepository.findAllByInvitedUserIdAndStatus(TEST_INVITEE_ID, InvitationStatus.PENDING))
                .thenReturn(java.util.List.of(invitation, otherInvitation)); // Both invitations are pending

        Invitation updatedInvitation = is.updateInvitation(TEST_INVITATION_ID, request, TEST_INVITEE_ID);

        Assertions.assertEquals(InvitationStatus.ACCEPTED, updatedInvitation.getStatus());
        Mockito.verify(institutionMemberService).addMember(institution, invitee, InstitutionRole.MEMBER);
        Mockito.verify(invitationRepository).save(invitation);
        Mockito.verify(invitationRepository).save(otherInvitation);
        Assertions.assertEquals(InvitationStatus.DECLINED, otherInvitation.getStatus());
    }

    // ========== DELETE INVITATION ==========

    @Test
    public void deleteInvitation_shouldThrowInvitationNotFoundException() {
        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(InvitationNotFoundException.class, () -> is.deleteInvitation(TEST_INVITATION_ID, TEST_DELETER_ID));
        Mockito.verify(invitationRepository, Mockito.never()).delete(Mockito.<Invitation>any());
    }

    @Test
    public void deleteInvitation_shouldThrowNotInstitutionAdmin_whenDeleterIsNotAdmin() {
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);
        Invitation invitation = new Invitation();

        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setId(TEST_INVITATION_ID);
        invitation.setInstitution(institution);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));
        Mockito.when(accessControlService.isAdmin(TEST_DELETER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> is.deleteInvitation(TEST_INVITATION_ID, TEST_DELETER_ID));
        Mockito.verify(invitationRepository, Mockito.never()).delete(Mockito.<Invitation>any());
    }

    @Test
    public void deleteInvitation_shouldDeleteInvitation() {
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);
        Invitation invitation = new Invitation();

        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setId(TEST_INVITATION_ID);
        invitation.setInstitution(institution);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));
        Mockito.when(accessControlService.isAdmin(TEST_DELETER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        is.deleteInvitation(TEST_INVITATION_ID, TEST_DELETER_ID);

        Mockito.verify(invitationRepository).delete(invitation);
    }

    // ========== GET INVITATION ==========

    @Test
    public void getInvitation_shouldReturnInvitation_whenRequesterIsInvitedUser() {
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        User user = new User();
        user.setId(TEST_INVITEE_ID);

        Invitation invitation = new Invitation();
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setId(TEST_INVITATION_ID);
        invitation.setInstitution(institution);
        invitation.setInvitedUser(user);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));

        Optional<Invitation> actual = is.getInvitationById(TEST_INVITATION_ID, TEST_INVITEE_ID);

        Assertions.assertTrue(actual.isPresent());
        Assertions.assertEquals(invitation, actual.get());
    }

    @Test
    public void getInvitation_shouldReturnInvitation_whenRequesterIsInstitutionAdmin() {
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        User user = new User();
        user.setId(TEST_INVITEE_ID);

        Invitation invitation = new Invitation();
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setId(TEST_INVITATION_ID);
        invitation.setInstitution(institution);
        invitation.setInvitedUser(user);

        Mockito.when(invitationRepository.findById(TEST_INVITATION_ID)).thenReturn(Optional.of(invitation));
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Optional<Invitation> actual = is.getInvitationById(TEST_INVITATION_ID, TEST_REQUESTER_ID);

        Assertions.assertTrue(actual.isPresent());
        Assertions.assertEquals(invitation, actual.get());
    }

    // ========== Find Invitation ========

    @Test
    public void findInvitation_shouldThrowNotUserException_whenRequesterIsNotQueryUser() {
        InvitationQuery query = new InvitationQuery();
        query.setUserId(TEST_REQUESTER_ID + 1);

        Assertions.assertThrows(NotUserException.class, () -> is.findInvitations(query, TEST_REQUESTER_ID, null));
    }

    @Test
    public void findInvitation_shouldThrowInstitutionNotFoundException_whenRequesterIsNotQueryInstitutionMember() {
        InvitationQuery query = new InvitationQuery();
        query.setUserId(TEST_REQUESTER_ID);
        query.setInstitutionId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> is.findInvitations(query, TEST_REQUESTER_ID, null));
    }

    @Test
    public void findInvitation_shouldThrowNotInstitutionAdminException_whenRequesterIsNotQueryInstitutionAdmin() {
        InvitationQuery query = new InvitationQuery();
        query.setUserId(TEST_REQUESTER_ID);
        query.setInstitutionId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> is.findInvitations(query, TEST_REQUESTER_ID, null));
    }

    @Test
    public void findInvitation_shouldReturnInvitation() {
        InvitationQuery query = new InvitationQuery();
        query.setUserId(TEST_REQUESTER_ID);
        query.setInstitutionId(TEST_INSTITUTION_ID);

        Invitation invitation = new Invitation();
        Invitation invitation2 = new Invitation();

        Page<Invitation> expected = new PageImpl<>(List.of(invitation, invitation2));

        Pageable pageable = PageRequest.of(0, 10);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(invitationRepository.findAll(Mockito.<Specification<Invitation>>any(), Mockito.eq(pageable))).thenReturn(expected);

        Slice<Invitation> actual = is.findInvitations(query, TEST_REQUESTER_ID, pageable);

        Assertions.assertEquals(expected, actual);
    }
}
