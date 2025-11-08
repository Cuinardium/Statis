package ar.edu.itba.pf.statis.invitation;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberRepository;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberTestClient;
import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

class InvitationIntegrationTest extends IntegrationTestBase {

    @Autowired
    InvitationTestClient invitationClient;

    @Autowired
    InvitationRepository invitationRepository;
    @Autowired
    InstitutionMemberRepository institutionMemberRepository;
    @Autowired
    InstitutionMemberTestClient institutionMemberClient;

    // ----------------------------------------------------
    // = ENDPOINT: GET /invitations =
    // ----------------------------------------------------

    @Nested
    class GetInvitationsTests {

        @Test
        void shouldReturn200_andListOwnInvitations() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Mitre")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = tokenHelper.issueAccessToken("sub-invitee");
            long userId = scenario.getUser("sub-invitee").getId();

            var response = invitationClient.getInvitations(token, "?userId=" + userId);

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
            String token = tokenHelper.issueAccessToken("sub-a");

            var response = invitationClient.getInvitations(token, "?userId=" + otherUserId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn403_whenFilteringByInstitutionWithoutAdminRights() {
            var scenario = factory.newScenario()
                    .createUser("sub-nonadmin")
                    .createInstitution("Dock Sud")
                    .addMember("sub-nonadmin", InstitutionRole.MEMBER)
                    .build();

            String token = tokenHelper.issueAccessToken("sub-nonadmin");
            long institutionId = scenario.institution().getId();

            var response = invitationClient.getInvitations(token, "?institutionId=" + institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenFilteringByInstitutionWithoutBeingMember() {
            var scenario = factory.newScenario()
                    .createUser("sub-nonmember")
                    .createInstitution("Dorrego")
                    .build();

            String token = tokenHelper.issueAccessToken("sub-nonmember");
            long institutionId = scenario.institution().getId();

            var response = invitationClient.getInvitations(token, "?institutionId=" + institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenFilteringByInstitutionThatDoesNotExist() {
            factory.newScenario().createUser("sub-nonmember").build();

            String token = tokenHelper.issueAccessToken("sub-nonmember");

            var response = invitationClient.getInvitations(token, "?institutionId=" + 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Validation {

            String token;

            @BeforeEach
            void setup() {
                factory.newScenario().createUser("sub-val");
                token = tokenHelper.issueAccessToken("sub-val");
            }

            @Test
            void shouldReturn400_whenUserIdNegative() {
                var response = invitationClient.getInvitations(token, "?userId=-5");
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenInstitutionIdNegative() {
                var response = invitationClient.getInvitations(token, "?institutionId=-10");
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenNoQueryParameters() {
                var response = invitationClient.getInvitations(token, "");
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // ----------------------------------------------------
    // = ENDPOINT: POST /invitations =
    // ----------------------------------------------------

    @Nested
    class PostInvitationTests {

        @Test
        void shouldReturn201_andPersistInvitation_whenAdminInvitesExistingUser() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-invitee", "invitee@mail.com")
                    .createInstitution("Los Andes")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();

            var request = new CreateInvitationRequest("invitee@mail.com", institutionId);
            var response = invitationClient.postInvitation(token, request);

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

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();

            var req = new CreateInvitationRequest("invitee@mail.com", institutionId);
            var response = invitationClient.postInvitation(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenInviteeEmailNotFound() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createInstitution("Sacachispas")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .build();

            String token = tokenHelper.issueAccessToken("sub-admin");

            var req = new CreateInvitationRequest(
                    "nonexistent@mail.com", scenario.institution().getId());
            var response = invitationClient.postInvitation(token, req);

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

            String token = tokenHelper.issueAccessToken("sub-admin");

            var req = new CreateInvitationRequest("member@mail.com", scenario.institution().getId());
            var response = invitationClient.postInvitation(token, req);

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

            String token = tokenHelper.issueAccessToken("sub-admin");

            var req = new CreateInvitationRequest("invitee@mail.com", scenario.institution().getId());
            var response = invitationClient.postInvitation(token, req);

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

                token = tokenHelper.issueAccessToken("sub-val");
                institutionId = scenario.institution().getId();
            }

            @Test
            void shouldReturn400_whenEmailIsBlank() {
                var req = new CreateInvitationRequest(" ", institutionId);
                var response = invitationClient.postInvitation(token, req);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenEmailIsNull() {
                String json = String.format(
                        "{\"inviteeEmail\":null,\"institutionId\":%d}", institutionId);
                var response = invitationClient.postInvitationRaw(token, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenInstitutionIdIsNull() {
                String json = String.format(
                        "{\"inviteeEmail\":\"valid@mail.com\",\"institutionId\":null}",
                        institutionId);
                var response = invitationClient.postInvitationRaw(token, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenInstitutionIdIsNegative() {
                String json = String.format(
                        "{\"inviteeEmail\":\"valid@mail.com\",\"institutionId\":-1}",
                        institutionId);
                var response = invitationClient.postInvitationRaw(token, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -------------------------------------------------------------
    // = ENDPOINT: GET /invitations/id =
    // -------------------------------------------------------------

    @Nested
    class GetInvitationByIdTests {

        @Test
        void shouldReturn200_whenRequestedByInvitedUser() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Ituzaingó")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = tokenHelper.issueAccessToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            var response = invitationClient.getInvitation(token, invitationId);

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

            String token = tokenHelper.issueAccessToken("sub-admin");
            long invitationId = scenario.invitations().getFirst().getId();

            var response = invitationClient.getInvitation(token, invitationId);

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

            String token = tokenHelper.issueAccessToken("sub-stranger");
            long invitationId = scenario.invitations().getFirst().getId();

            var response = invitationClient.getInvitation(token, invitationId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInvitationDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");
            String token = tokenHelper.issueAccessToken("sub-ghost");

            var response = invitationClient.getInvitation(token, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // --------------------------------------------------
    // = Endpoint: PATCH /invitations/id =
    // --------------------------------------------------

    @Nested
    class PatchInvitationTests {

        @Test
        void shouldReturn200_andAcceptInvitation_whenInvitedUserAccepts() {
            var scenario = factory.newScenario()
                    .createUser("sub-invitee")
                    .createUser("sub-admin")
                    .createInstitution("Berazategui")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = tokenHelper.issueAccessToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = invitationClient.patchInvitation(token, invitationId, request);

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

            String token = tokenHelper.issueAccessToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = invitationClient.patchInvitation(token, invitationId, request);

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

            String token = tokenHelper.issueAccessToken("sub-invitee");
            long acceptedInvitationId = acceptedInstitution.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = invitationClient.patchInvitation(token, acceptedInvitationId, request);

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

            String token = tokenHelper.issueAccessToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.DECLINED);
            var response = invitationClient.patchInvitation(token, invitationId, request);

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

            String token = tokenHelper.issueAccessToken(nonInviteeSub);
            long invitationId = scenario.invitations().getFirst().getId();

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = invitationClient.patchInvitation(token, invitationId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenInvitationDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");
            String token = tokenHelper.issueAccessToken("sub-ghost");

            var request = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            var response = invitationClient.patchInvitation(token, 1, request);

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

            String token = tokenHelper.issueAccessToken("sub-invitee");
            long invitationId = scenario.invitations().getFirst().getId();

            // Try to perform the opposite action
            InvitationStatus attemptedStatus = (alreadyHandledStatus == InvitationStatus.ACCEPTED)
                    ? InvitationStatus.DECLINED
                    : InvitationStatus.ACCEPTED;

            var request = new UpdateInvitationRequest(attemptedStatus);
            var response = invitationClient.patchInvitation(token, invitationId, request);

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

                token = tokenHelper.issueAccessToken("sub-val");
                invitationId = scenario.invitations().getFirst().getId();
            }

            @Test
            void shouldReturn400_whenStatusIsNull() {
                String json = "{\"status\":null}";
                var response = invitationClient.patchInvitationRaw(token, invitationId, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenStatusIsNotEnumValue() {
                String json = "{\"status\":\"NOT_ENUM_VALUE\"}";
                var response = invitationClient.patchInvitationRaw(token, invitationId, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -----------------------------------------------
    // = Endpoint: DELETE /invitations/id =
    // -----------------------------------------------

    @Nested
    class DeleteInvitationTests {

        @Test
        void shouldReturn204_andDeleteInvitation_whenAdmin() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-invitee")
                    .createInstitution("Los Andes")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-invitee", InvitationStatus.PENDING)
                    .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            long invitationId = scenario.invitations().getFirst().getId();

            var response = invitationClient.deleteInvitation(token, invitationId);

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

            String token = tokenHelper.issueAccessToken("sub-member");
            long invitationId = scenario.invitations().getFirst().getId();

            var response = invitationClient.deleteInvitation(token, invitationId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(invitationRepository.findById(invitationId)).isPresent();
        }

        @Test
        void shouldReturn404_whenInvitationDoesNotExist() {
            factory.newScenario().createUser("sub-admin");
            String token = tokenHelper.issueAccessToken("sub-admin");

            var response = invitationClient.deleteInvitation(token, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // --------------------------------------------------
    // = Event Listener Tests =
    // --------------------------------------------------

    @Nested
    class EventListenerTests {

        @Test
        void shouldDeleteAcceptedInvitation_whenUserRemovedFromInstitution() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-member", "member@mail.com")
                    .createInstitution("Test Institution")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-member", InvitationStatus.PENDING)
                    .build();

            // Accept the invitation first
            String memberToken = tokenHelper.issueAccessToken("sub-member");
            long invitationId = scenario.invitations().getFirst().getId();
            var acceptRequest = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            invitationClient.patchInvitation(memberToken, invitationId, acceptRequest);

            // Verify invitation is accepted and exists
            assertThat(invitationRepository.findById(invitationId)).isPresent();
            assertThat(invitationRepository.findById(invitationId).get().getStatus())
                    .isEqualTo(InvitationStatus.ACCEPTED);

            // Remove user from institution (this should trigger the event listener)
            String adminToken = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long memberId = scenario.getUser("sub-member").getId();
            
            institutionMemberClient.deleteMember(adminToken, institutionId, memberId);

            // Verify that the accepted invitation was deleted by the event listener
            assertThat(invitationRepository.findById(invitationId)).isEmpty();
        }

        @Test
        void shouldNotDeleteDeclinedInvitation_whenUserRemovedFromInstitution() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-member", "member@mail.com")
                    .createInstitution("Test Institution")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-member", InvitationStatus.PENDING)
                    .build();

            // Decline the invitation first
            String memberToken = tokenHelper.issueAccessToken("sub-member");
            long invitationId = scenario.invitations().getFirst().getId();
            var declineRequest = new UpdateInvitationRequest(InvitationStatus.DECLINED);
            invitationClient.patchInvitation(memberToken, invitationId, declineRequest);

            // Verify invitation is declined and exists
            assertThat(invitationRepository.findById(invitationId)).isPresent();
            assertThat(invitationRepository.findById(invitationId).get().getStatus())
                    .isEqualTo(InvitationStatus.DECLINED);

            // Remove user from institution (this should trigger the event listener)
            String adminToken = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long memberId = scenario.getUser("sub-member").getId();
            
            institutionMemberClient.deleteMember(adminToken, institutionId, memberId);

            // Verify that the declined invitation was NOT deleted by the event listener
            assertThat(invitationRepository.findById(invitationId)).isPresent();
            assertThat(invitationRepository.findById(invitationId).get().getStatus())
                    .isEqualTo(InvitationStatus.DECLINED);
        }

        @Test
        void shouldHandleMultipleUsersRemovedFromSameInstitution() {
            var scenario = factory.newScenario()
                    .createUser("sub-admin")
                    .createUser("sub-member1", "member1@mail.com")
                    .createUser("sub-member2", "member2@mail.com")
                    .createInstitution("Test Institution")
                    .addMember("sub-admin", InstitutionRole.ADMIN)
                    .inviteUser("sub-member1", InvitationStatus.PENDING)
                    .inviteUser("sub-member2", InvitationStatus.PENDING)
                    .build();

            // Accept both invitations
            String member1Token = tokenHelper.issueAccessToken("sub-member1");
            String member2Token = tokenHelper.issueAccessToken("sub-member2");
            
            long invitation1Id = scenario.invitations().get(0).getId();
            long invitation2Id = scenario.invitations().get(1).getId();
            
            var acceptRequest = new UpdateInvitationRequest(InvitationStatus.ACCEPTED);
            invitationClient.patchInvitation(member1Token, invitation1Id, acceptRequest);
            invitationClient.patchInvitation(member2Token, invitation2Id, acceptRequest);

            // Verify both invitations are accepted
            assertThat(invitationRepository.findById(invitation1Id)).isPresent();
            assertThat(invitationRepository.findById(invitation1Id).get().getStatus())
                    .isEqualTo(InvitationStatus.ACCEPTED);
            assertThat(invitationRepository.findById(invitation2Id)).isPresent();
            assertThat(invitationRepository.findById(invitation2Id).get().getStatus())
                    .isEqualTo(InvitationStatus.ACCEPTED);

            // Remove both users from institution
            String adminToken = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long member1Id = scenario.getUser("sub-member1").getId();
            long member2Id = scenario.getUser("sub-member2").getId();
            
            institutionMemberClient.deleteMember(adminToken, institutionId, member1Id);
            institutionMemberClient.deleteMember(adminToken, institutionId, member2Id);

            // Verify that both accepted invitations were deleted
            assertThat(invitationRepository.findById(invitation1Id)).isEmpty();
            assertThat(invitationRepository.findById(invitation2Id)).isEmpty();
        }
    }
}
