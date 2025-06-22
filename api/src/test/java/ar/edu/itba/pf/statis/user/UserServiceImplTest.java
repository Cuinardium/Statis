package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserIdentity;
import ar.edu.itba.pf.statis.user.exception.UserAlreadyExistsException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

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

    // ========== CREATE USER ==========

    @Test()
    public void createUser_shouldThrowUserAlreadyExistsException_whenSUBAlreadyExists() {
        // 1. Preconditions
        Mockito.when(userRepository.findBySub(TEST_USER_SUB)).thenReturn(Optional.of(new User()));
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(UserAlreadyExistsException.class, () -> us.createUser(null, new UserIdentity(TEST_USER_SUB, TEST_USER_EMAIL)));
        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createUser_shouldThrowUserAlreadyExistsException_whenEmailIsAlreadyInUse() {
        // 1. Preconditions
        Mockito.when(userRepository.findBySub(TEST_USER_SUB)).thenReturn(Optional.empty());
        Mockito.when(userRepository.findByEmail(TEST_USER_EMAIL)).thenReturn(Optional.of(new User()));
        // 2. Exercise class under test
        // 3. Meaningful assertions
        Assertions.assertThrows(UserAlreadyExistsException.class, () -> us.createUser(null, new UserIdentity(TEST_USER_SUB, TEST_USER_EMAIL)));
        Mockito.verify(userRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void createUser_shouldCreateUser() {
        // 1. Preconditions
        Mockito.when(userRepository.findBySub(TEST_USER_SUB)).thenReturn(Optional.empty());
        Mockito.when(userRepository.findByEmail(TEST_USER_EMAIL)).thenReturn(Optional.empty());
        Mockito.when(userRepository.save(Mockito.any(User.class))).thenAnswer(i -> i.getArguments()[0]);

        // 2. Exercise class under test
        User actual = us.createUser(new CreateUserRequest(TEST_USER_NAME, TEST_USER_BIRTHDATE), new UserIdentity(TEST_USER_SUB, TEST_USER_EMAIL));

        // 3. Meaningful assertions
        Assertions.assertEquals(TEST_USER_SUB, actual.getSub());
        Assertions.assertEquals(TEST_USER_NAME, actual.getName());
        Assertions.assertEquals(TEST_USER_EMAIL, actual.getEmail());
        Assertions.assertEquals(TEST_USER_BIRTHDATE, actual.getBirthDate());
    }

    // ========== GET USER BY ID ==========

    @Test
    public void getUserById_shouldReturnUser_whenUserAndRequesterShareInstitution() {
        User expected =  new User(TEST_USER_SUB, TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_BIRTHDATE);
        expected.setId(TEST_USER_ID);
        // 1. Preconditions
        Mockito.when(userRepository.findById(Mockito.eq(TEST_USER_ID)))
                .thenReturn(
                        Optional.of(
                               expected
                        )
                );
        Mockito.when(accessControlService.sharesInstitution(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(true);

        // 2. Exercise la class under test
        Optional<User> user = us.getUserById(TEST_USER_ID, TEST_REQUESTER_ID);

        // 3. Meaningful assertions
        Assertions.assertTrue(user.isPresent());
        Assertions.assertEquals(TEST_USER_ID, user.get().getId());
        Assertions.assertEquals(TEST_USER_SUB, user.get().getSub());
        Assertions.assertEquals(TEST_USER_NAME, user.get().getName());
        Assertions.assertEquals(TEST_USER_EMAIL, user.get().getEmail());
        Assertions.assertEquals(TEST_USER_BIRTHDATE, user.get().getBirthDate());
    }

    @Test
    public void getUserById_shouldReturnUser_whenUserAndRequesterAreTheSame() {
        User expected =  new User(TEST_USER_SUB, TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_BIRTHDATE);
        expected.setId(TEST_USER_ID);
        // 1. Preconditions
        Mockito.when(userRepository.findById(Mockito.eq(TEST_USER_ID)))
                .thenReturn(
                        Optional.of(
                                expected
                        )
                );

        // 2. Exercise class under test
        Optional<User> user = us.getUserById(TEST_USER_ID, TEST_USER_ID);

        // 3. Meaningful assertions
        Assertions.assertTrue(user.isPresent());
        Assertions.assertEquals(TEST_USER_ID, user.get().getId());
        Assertions.assertEquals(TEST_USER_SUB, user.get().getSub());
        Assertions.assertEquals(TEST_USER_NAME, user.get().getName());
        Assertions.assertEquals(TEST_USER_EMAIL, user.get().getEmail());
        Assertions.assertEquals(TEST_USER_BIRTHDATE, user.get().getBirthDate());
    }

    @Test
    public void getUserById_shouldReturnEmpty_whenUserAndRequesterDoNotShareInstitution() {
        // 1. Preconditions
        Mockito.when(accessControlService.sharesInstitution(TEST_USER_ID, TEST_REQUESTER_ID)).thenReturn(false);
        // 2. Exercise class under test
        Optional<User> user = us.getUserById(TEST_USER_ID, TEST_REQUESTER_ID);
        Assertions.assertFalse(user.isPresent());
    }

    // ========== GET USER BY SUB ==========
    @Test
    public void getUserBySub_shouldReturnUserForSUB() {
        User expected = new User(TEST_USER_SUB, TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_BIRTHDATE);
        expected.setId(TEST_USER_ID);
        // 1. Preconditions
        Mockito.when(userRepository.findBySub(TEST_USER_SUB))
                .thenReturn(
                        Optional.of(
                                expected
                        )
                );

        // 2. Exercise class under test
        Optional <User> user = us.getUserBySub(TEST_USER_SUB);

        // 3. Meaningful assertions
        Assertions.assertTrue(user.isPresent());
        Assertions.assertEquals(TEST_USER_ID, user.get().getId());
        Assertions.assertEquals(TEST_USER_SUB, user.get().getSub());
        Assertions.assertEquals(TEST_USER_NAME, user.get().getName());
        Assertions.assertEquals(TEST_USER_EMAIL, user.get().getEmail());
        Assertions.assertEquals(TEST_USER_BIRTHDATE, user.get().getBirthDate());
    }

    // ========== GET USER BY EMAIL ==========
    @Test
    public void getUserByEmail_shouldReturnUserForEmail() {
        User expected = new User(TEST_USER_SUB, TEST_USER_NAME, TEST_USER_EMAIL, TEST_USER_BIRTHDATE);
        expected.setId(TEST_USER_ID);
        // 1. Preconditions
        Mockito.when(userRepository.findByEmail(TEST_USER_EMAIL))
                .thenReturn(
                        Optional.of(
                                expected
                        )
                );

        // 2. Exercise class under test
        Optional <User> user = us.getUserByEmail(TEST_USER_EMAIL);

        // 3. Meaningful assertions
        Assertions.assertTrue(user.isPresent());
        Assertions.assertEquals(TEST_USER_ID, user.get().getId());
        Assertions.assertEquals(TEST_USER_SUB, user.get().getSub());
        Assertions.assertEquals(TEST_USER_NAME, user.get().getName());
        Assertions.assertEquals(TEST_USER_EMAIL, user.get().getEmail());
        Assertions.assertEquals(TEST_USER_BIRTHDATE, user.get().getBirthDate());
    }
}
