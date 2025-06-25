package ar.edu.itba.pf.statis.user;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;
import ar.edu.itba.pf.statis.testsupport.util.TestScenarioFactory.TestScenario;

class UserIntegrationTest extends IntegrationTestBase {

    @Autowired UserTestClient userClient;
    @Autowired UserRepository userRepo;

    // ─────────────────────────────────────────────────────────────────────────────
    // = ENDPOINT: POST /users =
    // ─────────────────────────────────────────────────────────────────────────────

    @Nested
    class PostUsersTests {


        @Test
        void shouldReturn201_andPersistUser_whenValidTokenAndRequest() {
            String sub = "sub-ok";
            String email = "ok@example.com";
            String token = tokenHelper.issueIdToken(sub, email, true);

            CreateUserRequest req = new CreateUserRequest("Alice", LocalDate.of(1990, 5, 20));
            var response = userClient.postUser(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getEmail()).isEqualTo(email);

            Optional<User> savedUser = userRepo.findBySub(sub);
            assertThat(savedUser).isPresent();
            assertThat(savedUser.get().getEmail()).isEqualTo(email);
            assertThat(savedUser.get().getName()).isEqualTo("Alice");
        }

        // @Test
        // void shouldReturn403_whenEmailNotVerified() {
        //     String token = tokenHelper.issueIdToken("sub-fail", "fail@example.com", false);
        //     CreateUserRequest req = new CreateUserRequest("Nope", LocalDate.of(2000, 1, 1));

        //     var response = userClient.postUser(token, req);

        //     assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        // }

        @Test
        void shouldReturn400_whenTokenMissingClaims() {
            String token = tokenHelper.issueAccessToken("sub-bad");
            CreateUserRequest req = new CreateUserRequest("NoClaims", LocalDate.of(1990, 1, 1));

            var response = userClient.postUser(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn409_whenUserAlreadyExists() {
            String token1 = tokenHelper.issueIdToken("sub-dup", "dup@example.com", true);
            userClient.postUser(token1, new CreateUserRequest("Dup", LocalDate.of(1995, 3, 15)));

            String token2 = tokenHelper.issueIdToken("sub-dup", "dup@example.com", true);
            var response =
                    userClient.postUser(token2, new CreateUserRequest("Dup", LocalDate.of(1995, 3, 15)));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Nested
        class Validation {

            String token;

            @BeforeEach
            void initToken() {
                token = tokenHelper.issueIdToken("sub-val", "val@example.com", true);
            }

            @Test
            void shouldReject_whenNameBlank() {
                CreateUserRequest req = new CreateUserRequest(" ", LocalDate.of(1990, 1, 1));
                var response = userClient.postUser(token, req);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReject_whenNameTooLong() {
                String name = "a".repeat(101);
                CreateUserRequest req = new CreateUserRequest(name, LocalDate.of(1990, 1, 1));
                var response = userClient.postUser(token, req);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReject_whenBirthDateInFuture() {
                CreateUserRequest req =
                        new CreateUserRequest("Future", LocalDate.now().plusDays(1));
                var response = userClient.postUser(token, req);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReject_whenNameNull() {
                String json = "{\"name\":null, \"birthDate\":\"1990-01-01\"}";
                var response = userClient.postUserRaw(token, json);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReject_whenBirthDateNull() {
                String json = "{\"name\":\"NullBirth\",\"birthDate\":null}";
                var response = userClient.postUserRaw(token, json);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReject_whenRequestBodyInvalid() {
                String json = "{\"name\":\"Invalid\", \"birthDate\":\"not-a-date\"}";
                var response = userClient.postUserRaw(token, json);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // = ENDPOINT: GET /users/{id} =
    // ─────────────────────────────────────────────────────────────────────────────

    @Nested
    class GetUserByIdTests {


        @Test
        void shouldReturn200_whenUserIsSelf() {
            String sub = "self-sub";
            String email = "self@mail.com";

            User user =
                    factory.newScenario()
                            .createUser(sub)
                            .createInstitution("MyInst")
                            .addMember(sub, InstitutionRole.ADMIN)
                            .build()
                            .users()
                            .getFirst();

            String token = tokenHelper.issueIdToken(sub, email);
            var response = userClient.get(token, user.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getEmail()).isEqualTo(user.getEmail());
        }

        @Test
        void shouldReturn200_whenUsersShareInstitution() {
            TestScenario scenario =
                    factory.newScenario()
                            .createUser("sub-1")
                            .createUser("sub-2")
                            .createInstitution("SharedInst")
                            .addMember("sub-1", InstitutionRole.MEMBER)
                            .addMember("sub-2", InstitutionRole.MEMBER)
                            .build();

            User requester = scenario.getUser("sub-1");
            User target = scenario.getUser("sub-2");

            String token = tokenHelper.issueIdToken(requester.getSub(), requester.getEmail());
            var response = userClient.get(token, target.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getEmail()).isEqualTo(target.getEmail());
        }

        @Test
        void shouldReturn404_whenUsersDoNotShareInstitution() {
            User user1 =
                    factory.newScenario()
                            .createUser("sub-a")
                            .createInstitution("InstA")
                            .addMember("sub-a", InstitutionRole.ADMIN)
                            .build()
                            .users()
                            .getFirst();

            User user2 =
                    factory.newScenario()
                            .createUser("sub-b")
                            .createInstitution("InstB")
                            .addMember("sub-b", InstitutionRole.ADMIN)
                            .build()
                            .users()
                            .getFirst();

            String token = tokenHelper.issueIdToken(user1.getSub(), user1.getEmail());
            var response = userClient.get(token, user2.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserDoesNotExist() {
            String token = tokenHelper.issueIdToken("ghost", "ghost@mail.com");
            var response = userClient.get(token, 999999L);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // = ENDPOINT: GET /users/me =
    // ─────────────────────────────────────────────────────────────────────────────

    @Nested
    class GetCurrentUserTests {

        @Test
        void shouldReturn200_whenUserExistsAndTokenValid() {
            // Arrange
            String sub = "sub-me";
            String email = "me@example.com";
            factory.newScenario().createUser(sub, email).build();

            String token = tokenHelper.issueIdToken(sub, email, true);

            // Act
            var response = userClient.getMe(token);

            // Assert
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getEmail()).isEqualTo(email);
        }

        @Test
        void shouldReturn404_whenUserDoesNotExist() {
            // Arrange
            String token = tokenHelper.issueIdToken("ghost-sub", "ghost@example.com", true);

            // Act
            var response = userClient.getMe(token);

            // Assert
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn401_whenNoToken() {
            var response = userClient.getMeWithoutToken();
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }

        @Test
        void shouldReturn401_whenInvalidToken() {
            var response = userClient.getMe("invalid.token");
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        }
    }
}
