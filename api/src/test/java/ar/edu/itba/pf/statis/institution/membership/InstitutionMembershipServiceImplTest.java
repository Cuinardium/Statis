package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


@ExtendWith(MockitoExtension.class)
public class InstitutionMembershipServiceImplTest {

    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_INSTITUTION_ID = 2L;
    private static final Long TEST_REQUESTER_ID = 3L;

    @Mock
    private InstitutionMemberRepository institutionMemberRepository;

    @Mock
    private AccessControlService accessControlService;

    @InjectMocks
    InstitutionMemberServiceImpl ims;

    // ========== ADD MEMBER ==========

    @Test
    public void shouldThrowAlreadyInInstitutionException_whenUserAlreadyInSaidInstitution() {
        User user = new User();
        user.setId(TEST_USER_ID);
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        Assertions.assertThrows(AlreadyInInstitutionException.class, () -> ims.addMember(institution, user, InstitutionRole.MEMBER));
    }

    @Test
    public void shouldThrowAlreadyInInstitutionException_whenUserIsInAnyInstitution() {
        User user = new User();
        user.setId(TEST_USER_ID);
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(accessControlService.isInAnInstitution(TEST_USER_ID)).thenReturn(true);

        Assertions.assertThrows(AlreadyInInstitutionException.class, () -> ims.addMember(institution, user, InstitutionRole.MEMBER));
    }

    @Test
    public void shouldAddMember () {
        User user = new User();
        user.setId(TEST_USER_ID);
        Institution institution = new Institution();
        institution.setId(TEST_INSTITUTION_ID);

        Mockito.when(accessControlService.isMember(TEST_USER_ID, TEST_INSTITUTION_ID)).thenReturn(false);
        Mockito.when(accessControlService.isInAnInstitution(TEST_USER_ID)).thenReturn(false);

        ims.addMember(institution, user, InstitutionRole.MEMBER);

        Mockito.verify(institutionMemberRepository).save(Mockito.any());
    }

    // ========== GET MEMBERS ==========

    @Test
    public void shouldThrowInstitutionNotFoundException_whenUserDoesNotExist () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ims.getMembers(TEST_INSTITUTION_ID, TEST_REQUESTER_ID, null));
    }

    @Test
    public void shouldGetAllMembers () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Pageable pageable = PageRequest.of(0, 10);

        ims.getMembers(TEST_INSTITUTION_ID, TEST_REQUESTER_ID, pageable);

        Mockito.verify(institutionMemberRepository).findAllByInstitutionId(Mockito.eq(TEST_INSTITUTION_ID), Mockito.eq(pageable));
    }

    // ========== GET MEMBER ==========

    @Test
    public void getMember_shouldThrowInstitutionNotFoundException_whenUserDoesNotExist () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Assertions.assertThrows(InstitutionNotFoundException.class, () -> ims.getMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID));
    }

    @Test
    public void getMember_shouldGetAllMembers () {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);

        ims.getMember(TEST_INSTITUTION_ID, TEST_USER_ID, TEST_REQUESTER_ID);

        Mockito.verify(institutionMemberRepository).findByInstitutionIdAndUserId(Mockito.eq(TEST_INSTITUTION_ID), Mockito.eq(TEST_USER_ID));
    }


}
