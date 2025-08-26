package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.exception.*;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Optional;


@ExtendWith(MockitoExtension.class)
public class InstitutionMembershipServiceImplTest {

    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_INSTITUTION_ID = 2L;
    private static final Long TEST_REQUESTER_ID = 3L;

    @Mock
    private InstitutionMemberRepository institutionMemberRepository;

    @Mock
    private AccessControlService accessControlService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    InstitutionMemberServiceImpl ims;

    // ========== ADD MEMBER ==========

    @Test
    public void addMember_shouldThrowAlreadyInInstitutionException_whenUserAlreadyInSaidInstitution() {
        User user = new User();
        user.setId(TEST_USER_ID);
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(AlreadyInInstitutionException.class, () -> ims.addMember(institution, user, InstitutionRole.MEMBER));

        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void addMember_shouldThrowAlreadyInInstitutionException_whenUserIsInAnyInstitution() {
        User user = new User();
        user.setId(TEST_USER_ID);
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(accessControlService.isInAnInstitution(TEST_USER_ID)).thenReturn(true);

        Assertions.assertThrows(AlreadyInInstitutionException.class, () -> ims.addMember(institution, user, InstitutionRole.MEMBER));

        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void addMember_shouldAddMember () {
        User user = new User();
        user.setId(TEST_USER_ID);
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(accessControlService.isInAnInstitution(TEST_USER_ID)).thenReturn(false);

        ims.addMember(institution, user, InstitutionRole.MEMBER);

        Mockito.verify(institutionMemberRepository).save(Mockito.any());
        Mockito.verify(eventPublisher).publishEvent(Mockito.any());
    }

    // ========== GET MEMBERS ==========

    @Test
    public void getMembers_shouldThrowInstitutionNotFoundException_whenUserDoesNotExist () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ims.getMembers(TEST_INSTITUTION_ID, null, TEST_REQUESTER_ID));

        Mockito.verify(institutionMemberRepository, Mockito.never()).findAllByInstitutionId(Mockito.any(), Mockito.any());
    }

    @Test
    public void getMembers_shouldGetAllMembers () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Pageable pageable = PageRequest.of(0, 10);

        ims.getMembers(TEST_INSTITUTION_ID, pageable, TEST_REQUESTER_ID);

        Mockito.verify(institutionMemberRepository).findAllByInstitutionId(Mockito.eq(TEST_INSTITUTION_ID), Mockito.eq(pageable));
    }

    // ========== GET MEMBER ==========

    @Test
    public void getMember_shouldThrowInstitutionNotFoundException_whenUserDoesNotExist () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ims.getMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));

        Mockito.verify(institutionMemberRepository, Mockito.never()).findByInstitutionIdAndUserId(Mockito.any(), Mockito.any());
    }

    @Test
    public void getMember_shouldGetMember () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        ims.getMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID);

        Mockito.verify(institutionMemberRepository).findByInstitutionIdAndUserId(Mockito.eq(TEST_INSTITUTION_ID), Mockito.eq(TEST_USER_ID));
    }

    // ========== UPDATE MEMBER ==========

    @Test
    public void updateMember_shouldThrowInstitutionNotFoundException_whenMemberDoesNotExist () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldThrowNotInstitutionAdminException_whenRequesterIsNotAdmin () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.ADMIN);
        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.MEMBER);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldIgnoreTheCall_whenRequesterIsAdminAndNewRoleEqualsOldRole() {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.MEMBER);
        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.MEMBER);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        InstitutionMember member = ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID);

        Assertions.assertEquals(member, institutionMember);

        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
        request.setRole(InstitutionRole.ADMIN);
        institutionMember.setRole(InstitutionRole.ADMIN);

        member = ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID);

        Assertions.assertEquals(member, institutionMember);

        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());

        request.setRole(InstitutionRole.CREATOR);
        institutionMember.setRole(InstitutionRole.CREATOR);
        member = ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID);

        Assertions.assertEquals(member, institutionMember);

        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldThrowForbiddenRoleUpdateException_whenTryingToSetANewCreator () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.CREATOR);
        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.MEMBER);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(ForbiddenRoleUpdateException.class, () -> ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldThrowForbiddenRoleUpdateException_whenTryingToDowngradeCreatorToMember () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.MEMBER);

        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.CREATOR);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(ForbiddenRoleUpdateException.class, () -> ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldThrowForbiddenRoleUpdateException_whenTryingToDowngradeCreatorToAdmin () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.ADMIN);

        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.CREATOR);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(ForbiddenRoleUpdateException.class, () -> ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldThrowForbiddenRoleUpdateException_whenNonCreatorTriesDowngradingAdminToMember () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.MEMBER);

        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.ADMIN);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isCreator(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(ForbiddenRoleUpdateException.class, () -> ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldThrowUserInTeamException_tryingToSetTeamMemberAsAdmin () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.ADMIN);

        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.MEMBER);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isInATeam(TEST_USER_ID)).thenReturn(true);

        Assertions.assertThrows(UserInTeamException.class, () -> ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void updateMember_shouldUpdate_whenCreatorDowngradesAdminToMember () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.MEMBER);

        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.ADMIN);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isCreator(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID);

        Mockito.verify(institutionMemberRepository).save(institutionMember);
    }

    @Test
    public void updateMember_shouldUpdate_whenCreatorOrAdminUpgradesMemberToAdmin () {
        UpdateInstitutionMemberRequest request = new UpdateInstitutionMemberRequest();
        request.setRole(InstitutionRole.ADMIN);

        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.MEMBER);

        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(
                Optional.of(institutionMember)
        );
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        ims.updateMember(TEST_INSTITUTION_ID, TEST_USER_ID, request, TEST_REQUESTER_ID);

        Mockito.verify(institutionMemberRepository).save(institutionMember);
    }

    // ========== DELETE MEMBER ==========
    @Test
    public void deleteMember_shouldThrowInstitutionNotFoundException_whenRequesterIsNotInstitutionMember () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).delete(Mockito.any());
    }

    @Test
    public void deleteMember_shouldThrowNotInstitutionAdminException_whenRequesterIsNotInstitutionAdmin () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(NotInstitutionAdminException.class, () -> ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).delete(Mockito.any());
    }

    @Test
    public void deleteMember_shouldThrowUserNotFoundException_whenUserToDeleteIsNotInInstitution () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(Optional.empty());

        Assertions.assertThrows(UserNotFoundException.class, () -> ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).delete(Mockito.any());
    }

    @Test
    public void deleteMember_shouldThrowForbiddenMemberDeleteException_whenTryingToDeleteCreator () {
        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.CREATOR);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(Optional.of(institutionMember));

        Assertions.assertThrows(ForbiddenMemberDeleteException.class, () -> ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).delete(Mockito.any());
    }

    @Test
    public void deleteMember_shouldThrowForbiddenMemberDeleteException_whenNonCreatorTriesToDeleteAdmin () {
        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.ADMIN);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(Optional.of(institutionMember));
        Mockito.when(accessControlService.isCreator(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(ForbiddenMemberDeleteException.class, () -> ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).delete(Mockito.any());
    }

    @Test
    public void deleteMember_shouldThrowUserInTeamException_whenMemberIsStillInATeam () {
        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.MEMBER);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(Optional.of(institutionMember));
        Mockito.when(accessControlService.isInATeam(TEST_USER_ID)).thenReturn(true);

        Assertions.assertThrows(UserInTeamException.class, () -> ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).delete(Mockito.any());

        institutionMember.setRole(InstitutionRole.ADMIN);
        Mockito.when(accessControlService.isCreator(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(UserInTeamException.class, () -> ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
        Mockito.verify(institutionMemberRepository, Mockito.never()).delete(Mockito.any());
    }

    @Test
    public void deleteMember_shouldDeleteUser () {
        InstitutionMember institutionMember = new InstitutionMember();
        institutionMember.setRole(InstitutionRole.MEMBER);
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isAdmin(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionMemberRepository.findByInstitutionIdAndUserId(TEST_INSTITUTION_ID, TEST_USER_ID)).thenReturn(Optional.of(institutionMember));
        Mockito.when(accessControlService.isInATeam(TEST_USER_ID)).thenReturn(false);

        ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID);

        institutionMember.setRole(InstitutionRole.ADMIN);
        Mockito.when(accessControlService.isCreator(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(accessControlService.isInATeam(TEST_USER_ID)).thenReturn(false);

        ims.deleteMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID);
        Mockito.verify(institutionMemberRepository, Mockito.times(2)).delete(Mockito.any());
    }
}
