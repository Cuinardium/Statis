package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.access.AccessControlServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    private static final Long TEST_USER_ID = 1L;
    private static final String TEST_USER_SUB = "testUserSub";
    private static final String TEST_USER_NAME = "testUserName";
    private static final String TEST_USER_EMAIL = "testUserEmail";
    private static final LocalDate TEST_USER_BIRTHDATE = LocalDate.now();

    private static final Long TEST_REQUESTER_ID = 2L;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccessControlService accessControlService;

    @InjectMocks
    private UserServiceImpl us;

    @Test
    public void shouldReturnUser_whenUserAndRequesterShareInstitution() {
        // 1. Precondiciones
        Mockito.when(userRepository.findById(Mockito.eq(TEST_USER_ID)))
                .thenReturn(
                        Optional.of(
                                new User(TEST_USER_SUB, TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_BIRTHDATE)
                        )
                );
        Mockito.when(accessControlService.sharesInstitution(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(true);

        // 2. Ejercitar la class under test
        Optional<User> user = us.getUserById(TEST_USER_ID, TEST_REQUESTER_ID);

        // 3. Meaningful assertions
        Assertions.assertTrue(user.isPresent());
        // TODO: should we add a builder to propperly attach userID?
        // Assertions.assertEquals(TEST_USER_ID, user.get().getId());
        Assertions.assertEquals(TEST_USER_SUB, user.get().getSub());
        Assertions.assertEquals(TEST_USER_NAME, user.get().getName());
        Assertions.assertEquals(TEST_USER_EMAIL, user.get().getEmail());
        Assertions.assertEquals(TEST_USER_BIRTHDATE, user.get().getBirthDate());
    }

    @Test
    public void shouldReturnUser_whenUserAndRequesterAreTheSame() {
        // 1. Precondiciones
        Mockito.when(userRepository.findById(Mockito.eq(TEST_USER_ID)))
                .thenReturn(
                        Optional.of(
                                new User(TEST_USER_SUB, TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_BIRTHDATE)
                        )
                );

        // 2. Ejercitar la class under test
        Optional<User> user = us.getUserById(TEST_USER_ID, TEST_USER_ID);

        // 3. Meaningful assertions
        Assertions.assertTrue(user.isPresent());
        // TODO: should we add a builder to propperly attach userID?
        // Assertions.assertEquals(TEST_USER_ID, user.get().getId());
        Assertions.assertEquals(TEST_USER_SUB, user.get().getSub());
        Assertions.assertEquals(TEST_USER_NAME, user.get().getName());
        Assertions.assertEquals(TEST_USER_EMAIL, user.get().getEmail());
        Assertions.assertEquals(TEST_USER_BIRTHDATE, user.get().getBirthDate());
    }

    @Test
    public void shouldReturnEmpty_whenUserAndRequesterDONTShareInstitution() {
        // 1. Precondiciones
        Mockito.when(accessControlService.sharesInstitution(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(false);
        // 2. Ejercitar la class under test
        Optional<User> user = us.getUserById(TEST_USER_ID, TEST_REQUESTER_ID);
        Assertions.assertFalse(user.isPresent());
    }
}
