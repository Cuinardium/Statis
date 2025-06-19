package ar.edu.itba.pf.statis.invitation;

import static org.assertj.core.api.Assertions.*;

import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberRepository;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationDto;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;
import ar.edu.itba.pf.statis.util.MockOAuth2ServerInitializer;
import ar.edu.itba.pf.statis.util.SliceResponse;
import ar.edu.itba.pf.statis.util.TestScenarioFactory;

import no.nav.security.mock.oauth2.MockOAuth2Server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = { MockOAuth2ServerInitializer.class })
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class InvitationIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @Autowired
    MockOAuth2Server mockOAuth2Server;
    @Autowired
    TestRestTemplate restTemplate;

    @Autowired
    TestScenarioFactory factory;

    @Autowired
    InvitationRepository invitationRepository;
    @Autowired
    InstitutionMemberRepository institutionMemberRepository;

    private String issueToken(String sub) {
        return mockOAuth2Server.issueToken("default", sub).serialize();
    }

    @BeforeEach
    void clearDatabase() {
        factory.reset();
    }

    // ----------------------------------------------------
    // = ENDPOINT: GET /invitations =
    // ----------------------------------------------------

    @Nested
    class GetInvitationsTests {

        private ResponseEntity<SliceResponse<InvitationDto>> getInvitations(
                String token, String queryParams) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            String url = "/invitations" + queryParams;

            return restTemplate.exchange(
                    url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                    });
        }

        @Test
        void shouldReturn200_andListOwnInvitations() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Mitre")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-invitee");
            long userId = scenario.getUser("sub-invitee").getId();

            var response = getInvitations(token, "?userId=" + userId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).hasSize(1);
            assertThat(response.getBody().content().getFirst().getStatus())
                    .isEqualTo(InvitationStatus.PENDING);
        }

        @Test
        void shouldReturn403_whenFilteringByAnotherUser() {
            var scenario = factory.newScenario()
                    .createUser("sub-a")
                    .createUser("sub-b")
                    .createInstitution("Merlo")
                    .addMember("sub-a", InstitutionRole.MEMBER)
                    .build();

            long otherUserId = scenario.getUser("sub-b").getId();
            String token = issueToken("sub-a");

            var response = getInvitations(token, "?userId=" + otherUserId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn403_whenFilteringByInstitutionWithoutAdminRights() {
            var scenario = factory.newScenario()
                    .createUser("sub-nonadmin")
                    .createInstitution("Dock Sud")
                    .addMember("sub-nonadmin", InstitutionRole.MEMBER)
                    .build();

            String token = issueToken("sub-nonadmin");
            long institutionId = scenario.institution().getId();

            var response = getInvitations(token, "?institutionId=" + institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenFilteringByInstitutionWithoutBeingMember() {
            var scenario = factory.newScenario()
                    .createUser("sub-nonmember")
                    .createInstitution("Dorrego")
                    .build();

            String token = issueToken("sub-nonmember");
            long institutionId = scenario.institution().getId();

            var response = getInvitations(token, "?institutionId=" + institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenFilteringByInstitutionThatDoesNotExist() {
            factory.newScenario().createUser("sub-nonmember").build();

            String token = issueToken("sub-nonmember");

            var response = getInvitations(token, "?institutionId=" + 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Validation {

            String token;

            @BeforeEach
            void setup() {
                factory.newScenario().createUser("sub-val");
                token = issueToken("sub-val");
            }

            @Test
            void shouldReturn400_whenUserIdNegative() {
                var response = getInvitations(token, "?userId=-5");
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenInstitutionIdNegative() {
                var response = getInvitations(token, "?institutionId=-10");
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenNoQueryParameters() {
                var response = getInvitations(token, "");
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // ----------------------------------------------------
    // = ENDPOINT: POST /invitations =
    // ----------------------------------------------------

    @Nested
    class PostInvitationTests {

        private ResponseEntity<InvitationDto> postInvitation(
                String token, CreateInvitationRequest body) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.postForEntity(
                    "/invitations", new HttpEntity<>(body, headers), InvitationDto.class);
        }

        private ResponseEntity<String> postInvitationRaw(String token, String json) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.postForEntity(
                    "/invitations", new HttpEntity<>(json, headers), String.class);
        }

        @Test
        void shouldReturn201_andPersistInvitation_whenAdminInvitesExistingUser() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-invitee", "invitee@mail.com")
                    .createInstitution("Los Andes")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .build();

            String token = issueToken("sub-admin");
            long institutionId = scenario.institution().getId();

            var request = new CreateInvitationRequest("invitee@mail.com", institutionId);
            var response = postInvitation(token, request);

            var userId = scenario.getUser("sub-invitee").getId();

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getInviteeId()).isEqualTo(userId);
            assertThat(response.getBody().getInstitutionId()).isEqualTo(institutionId);

            var invitationId = response.getBody().getId();

            assertThat(invitationRepository.findAll().size()).isEqualTo(1);
            assertThat(invitationRepository.findById(invitationId)).isPresent();

            var invitation = invitationRepository.findById(invitationId).get();

            assertThat(invitation.getInvitedUser().getId()).isEqualTo(userId);
            assertThat(invitation.getInstitution().getId()).isEqualTo(institutionId);
            assertThat(invitation.getStatus()).isEqualTo(InvitationStatus.PENDING);
        }

        @Test
        void shouldReturn403_whenUserIsNotAdmin() {
            var scenario = factory.newScenario()
                    .createUser("sub-member")
                    .createUser("sub-invitee", "invitee@mail.com")
                    .createInstitution("Laferrere")
                    .addMember("sub-member", InstitutionRole.MEMBER)
                    .build();

            String token = issueToken("sub-member");
            long institutionId = scenario.institution().getId();

            var req = new CreateInvitationRequest("invitee@mail.com", institutionId);
            var response = postInvitation(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenInviteeEmailNotFound() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createInstitution("Sacachispas")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .build();

            String token = issueToken("sub-admin");

            var req = new CreateInvitationRequest(
                    "nonexistent@mail.com", scenario.institution().getId());
            var response = postInvitation(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn409_whenInviteeAlreadyInInstitution() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-member", "member@mail.com")
                    .createInstitution("Fénix")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .addMember("sub-member", InstitutionRole.MEMBER)
                    .build();

            String token = issueToken("sub-admin");

            var req = new CreateInvitationRequest("member@mail.com", scenario.institution().getId());
            var response = postInvitation(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        void shouldReturn409_whenInvitationAlreadyExists() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-invitee", "invitee@mail.com")
                    .createInstitution("Tristán Suárez")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-admin");

            var req = new CreateInvitationRequest("invitee@mail.com", scenario.institution().getId());
            var response = postInvitation(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Nested
        class Validation {

            String token;
            long institutionId;

            @BeforeEach
            void setup() {
                var scenario = factory.newScenario()
                        .createUser("sub-val")
                        .createUser("sub-invitee", "valid@mail.com")
                        .createInstitution("Excursionistas")
                        .addMember("sub-val", InstitutionRole.ADMIN)
                        .build();

                token = issueToken("sub-val");
                institutionId = scenario.institution().getId();
            }

            @Test
            void shouldReturn400_whenEmailIsBlank() {
                var req = new CreateInvitationRequest(" ", institutionId);
                var response = postInvitation(token, req);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenEmailIsNull() {
                String json = String.format(
                        "{\"inviteeEmail\":null,\"institutionId\":%d}", institutionId);
                var response = postInvitationRaw(token, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenInstitutionIdIsNull() {
                String json = String.format(
                        "{\"inviteeEmail\":\"valid@mail.com\",\"institutionId\":null}",
                        institutionId);
                var response = postInvitationRaw(token, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenInstitutionIdIsNegative() {
                String json = String.format(
                        "{\"inviteeEmail\":\"valid@mail.com\",\"institutionId\":-1}",
                        institutionId);
                var response = postInvitationRaw(token, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -------------------------------------------------------------
    // = ENDPOINT: GET /invitations/id =
    // -------------------------------------------------------------

    @Nested
    class GetInvitationByIdTests {

        private ResponseEntity<InvitationDto> getInvitation(String token, long invitationId) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            return restTemplate.exchange(
                    "/invitations/" + invitationId, HttpMethod.GET, entity, InvitationDto.class);
        }

        @Test
        void shouldReturn200_whenRequestedByInvitedUser() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Ituzaingó")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-invitee");
            long invitationId = scenario.invitations().get(0).getId();

            var response = getInvitation(token, invitationId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getId()).isEqualTo(invitationId);
        }

        @Test
        void shouldReturn200_whenRequestedByAdmin() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("San Telmo")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-admin");
            long invitationId = scenario.invitations().get(0).getId();

            var response = getInvitation(token, invitationId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getId()).isEqualTo(invitationId);
        }

        @Test
        void shouldReturn404_whenRequestedByUnrelatedUser() {

            var scenario = factory.newScenario()
                    .createUser("sub-stranger")
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Alte. Brown")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-stranger");
            long invitationId = scenario.invitations().get(0).getId();

            var response = getInvitation(token, invitationId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInvitationDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");
            String token = issueToken("sub-ghost");

            var response = getInvitation(token, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // --------------------------------------------------
    // = Endpoint: PATCH /invitations/id =
    // --------------------------------------------------

    @Nested
    class PatchInvitationTests {

        private ResponseEntity<InvitationDto> patchInvitation(
                String token, long invitationId, UpdateInvitationRequest body) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<UpdateInvitationRequest> entity = new HttpEntity<>(body, headers);
            return restTemplate.exchange(
                    "/invitations/" + invitationId, HttpMethod.PATCH, entity, InvitationDto.class);
        }

        private ResponseEntity<String> patchInvitationRaw(
                String token, long invitationId, String json) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(json, headers);
            return restTemplate.exchange(
                    "/invitations/" + invitationId, HttpMethod.PATCH, entity, String.class);
        }

        @Test
        void shouldReturn200_andAcceptInvitation_whenInvitedUserAccepts() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Berazategui")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = patchInvitation(token, invitationId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getStatus()).isEqualTo(InvitationStatus.ACCEPTED);

            assertThat(invitationRepository.findById(invitationId)).isPresent();

            var invitation = invitationRepository.findById(invitationId).get();

            assertThat(invitation.getStatus()).isEqualTo(InvitationStatus.ACCEPTED);
        }

        @Test
        void shouldReturn200_andSetUserAsMember_whenInvitedUserAccepts() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Berazategui")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = patchInvitation(token, invitationId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            long institutionId = scenario.institution().getId();
            long inviteeId = scenario.getUser("sub-invitee").getId();

            assertThat(
                    institutionMemberRepository.findByInstitutionIdAndUserId(
                            institutionId, inviteeId))
                    .isPresent();
            var member = institutionMemberRepository
                    .findByInstitutionIdAndUserId(institutionId, inviteeId)
                    .get();

            assertThat(member.getRole()).isEqualTo(InstitutionRole.MEMBER);
        }

        @Test
        void shouldReturn200_andDeclineOtherInvitations_whenInvitedUserAccepts() {
            factory.newScenario().createUser("sub-invitee").build();

            var acceptedInstitution = factory.newScenario()
                    .createUser("sub-admin")
                    .createInstitution("Berazategui")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            var declinedInstitution = factory.newScenario()
                    .createUser("sub-other-admin")
                    .createInstitution("Berazategui")
                    .addMember("sub-other-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-invitee");
            long acceptedInvitationId = acceptedInstitution.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = patchInvitation(token, acceptedInvitationId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            long declinedInvitationId = declinedInstitution.invitations().getFirst().getId();
            assertThat(invitationRepository.findById(declinedInvitationId)).isPresent();
            assertThat(invitationRepository.findById(declinedInvitationId).get().getStatus())
                    .isEqualTo(InvitationStatus.DECLINED);
        }

        @Test
        void shouldReturn200_andDeclineInvitation_whenInvitedUserDeclines() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Atlanta")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.DECLINED);
            var response = patchInvitation(token, invitationId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getStatus()).isEqualTo(InvitationStatus.DECLINED);

            var invitation = invitationRepository.findById(invitationId).get();
            assertThat(invitation.getStatus()).isEqualTo(InvitationStatus.DECLINED);
        }

        @ParameterizedTest
        @ValueSource(strings = { "sub-other", "sub-admin" })
        void shouldReturn403_whenNonInviteeTriesToUpdate(String nonInviteeSub) {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-other")
                    .createUser("sub-admin")
                    .createInstitution("Estudiantes")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken(nonInviteeSub);
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = patchInvitation(token, invitationId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenInvitationDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");
            String token = issueToken("sub-ghost");

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = patchInvitation(token, 1, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @ParameterizedTest
        @EnumSource(value = InvitationStatus.class, names = { "ACCEPTED", "DECLINED" })
        void shouldReturn400_whenInvitationAlreadyHandled(InvitationStatus alreadyHandledStatus) {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Deportivo Morón")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", alreadyHandledStatus)
                    .build();

            String token = issueToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            // Try to perform the opposite action
            InvitationStatus attemptedStatus = (alreadyHandledStatus == InvitationStatus.ACCEPTED)
                    ? InvitationStatus.DECLINED
                    : InvitationStatus.ACCEPTED;

            var request = new UpdateInvitationRequest(attemptedStatus);
            var response = patchInvitation(token, invitationId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Nested
        class Validation {

            String token;
            long invitationId;

            @BeforeEach
            void setup() {
                var scenario = factory.newScenario()
                        .createUser("sub-val")
                        .createUser("sub-admin")
                        .createInstitution("Argentino de Quilmes")
                        .addMember("sub-admin", InstitutionRole.ADMIN)
                        .inviteUser("sub-val", InvitationStatus.PENDING)
                        .build();

                token = issueToken("sub-val");
                invitationId = scenario.invitations().getFirst().getId();
            }

            @Test
            void shouldReturn400_whenStatusIsNull() {
                String json = "{\"status\":null}";
                var response = patchInvitationRaw(token, invitationId, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenStatusIsNotEnumValue() {
                String json = "{\"status\":\"NOT_ENUM_VALUE\"}";
                var response = patchInvitationRaw(token, invitationId, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -----------------------------------------------
    // = Endpoint: DELETE /invitations/id =
    // -----------------------------------------------

    @Nested
    class DeleteInvitationTests {

        private ResponseEntity<Void> deleteInvitation(String token, long invitationId) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            return restTemplate.exchange(
                    "/invitations/" + invitationId, HttpMethod.DELETE, entity, Void.class);
        }

        @Test
        void shouldReturn204_andDeleteInvitation_whenAdmin() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-invitee")
                    .createInstitution("Los Andes")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-admin");
            long invitationId = scenario.invitations().getFirst().getId();

            var response = deleteInvitation(token, invitationId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
            assertThat(invitationRepository.findById(invitationId)).isEmpty();
        }

        @Test
        void shouldReturn403_whenUserIsNotAdmin() {
            var scenario = factory.newScenario()
                    .createUser("sub-member")
                    .createUser("sub-invitee")
                    .createInstitution("Villa Dálmine")
                    .addMember("sub-member", InstitutionRole.MEMBER)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = issueToken("sub-member");
            long invitationId = scenario.invitations().get(0).getId();

            var response = deleteInvitation(token, invitationId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(invitationRepository.findById(invitationId)).isPresent();
        }

        @Test
        void shouldReturn404_whenInvitationDoesNotExist() {
            factory.newScenario().createUser("sub-admin");
            String token = issueToken("sub-admin");

            var response = deleteInvitation(token, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }
}
