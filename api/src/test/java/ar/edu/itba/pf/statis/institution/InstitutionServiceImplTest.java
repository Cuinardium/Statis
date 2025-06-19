package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.user.UserService;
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
    public void shouldReturnEmpty_whenRequesterIsNotMember() {
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(false);

        Optional<Institution> institution = is.getInstitutionById(TEST_INSTITUTION_ID, TEST_REQUESTER_ID);

        Assertions.assertTrue(institution.isEmpty());
    }

    @Test
    public void shouldReturnInstitution_whenRequesterIsMember() {
        Institution institution = new Institution();
        Mockito.when(accessControlService.isMember(TEST_REQUESTER_ID, TEST_INSTITUTION_ID)).thenReturn(true);
        Mockito.when(institutionRepository.findById(TEST_INSTITUTION_ID)).thenReturn(Optional.of(institution));

        Optional<Institution> maybeInstitution = is.getInstitutionById(TEST_INSTITUTION_ID, TEST_REQUESTER_ID);

        Assertions.assertTrue(maybeInstitution.isPresent());
        Assertions.assertEquals(institution, maybeInstitution.get());
    }

}
