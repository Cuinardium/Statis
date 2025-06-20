package ar.edu.itba.pf.statis.institution.membership;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.util.stream.Stream;

public class InstitutionMemberIntegrationTest extends IntegrationTestBase {

    @Autowired private InstitutionMemberTestClient memberClient;
    @Autowired private InstitutionMemberRepository memberRepository;

    // --------------------------------------------
    // = Endpoint: GET /institutions/id/members =
    // --------------------------------------------

    @Nested
    class GetInstitutionMembersTests {

        @Test
        void shouldReturn200_andListMembers_whenUserIsMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-member")
                            .createInstitution("Villa San Carlos")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();

            var response = memberClient.getMembers(token, institutionId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).hasSize(2);
        }

        @Test
        void shouldReturn404_whenUserIsNotMemberOfInstitution() {

            var scenario =
                    factory.newScenario()
                            .createUser("sub-out")
                            .createUser("sub-in")
                            .createInstitution("San Miguel")
                            .addMember("sub-in", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-out");
            long institutionId = scenario.institution().getId();

            var response = memberClient.getMembers(token, institutionId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");
            String token = tokenHelper.issueAccessToken("sub-ghost");

            var response = memberClient.getMembers(token, 999999L, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Paging {

            String token;
            long institutionId;

            @BeforeEach
            void setup() {
                var builder =
                        factory.newScenario()
                                .createUser("sub-paging")
                                .createInstitution("Defensores Unidos")
                                .addMember("sub-paging", InstitutionRole.ADMIN);

                for (int i = 1; i <= 5; i++) {
                    String sub = "sub-" + i;
                    String email = "user" + i + "@mail.com";
                    builder.createUser(sub, email).addMember(sub, InstitutionRole.MEMBER);
                }

                var scenario = builder.build();
                token = tokenHelper.issueAccessToken("sub-paging");
                institutionId = scenario.institution().getId();
            }

            @Test
            void shouldReturnFirstPage_withCorrectFlagsAndContent() {
                var response = memberClient.getPage(token, institutionId, 0, 3);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).hasSize(3);
                assertThat(slice.first()).isTrue();
                assertThat(slice.last()).isFalse();
                assertThat(slice.empty()).isFalse();
            }

            @Test
            void shouldReturnSecondPage_withRemainingResults() {
                var response = memberClient.getPage(token, institutionId, 1, 3);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).hasSize(3); // 6 total members (admin + 5)
                assertThat(slice.first()).isFalse();
                assertThat(slice.last()).isTrue();
                assertThat(slice.empty()).isFalse();
            }

            @Test
            void shouldReturnEmptySlice_whenPageOutOfRange() {
                var response = memberClient.getPage(token, institutionId, 5, 3);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).isEmpty();
                assertThat(slice.empty()).isTrue();
                assertThat(slice.first()).isFalse();
                assertThat(slice.last()).isTrue();
            }
        }
    }

    // --------------------------------------------
    // = Endpoint: GET /institutions/id/members/userid =
    // --------------------------------------------

    @Nested
    class GetInstitutionMemberByIdTests {

        @Test
        void shouldReturn200_andReturnMember_whenRequesterIsMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-member")
                            .createInstitution("Deportivo Riestra")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();
            long targetUserId = scenario.getUser("sub-admin").getId();

            var response = memberClient.getMember(token, institutionId, targetUserId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getUserId()).isEqualTo(targetUserId);
        }

        @Test
        void shouldReturn404_whenRequesterIsNotMember() {
            factory.newScenario().createUser("sub-out");

            var scenario =
                    factory.newScenario()
                            .createUser("sub-in")
                            .createInstitution("Nueva Chicago")
                            .addMember("sub-in", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-out");
            long institutionId = scenario.institution().getId();
            long targetUserId = scenario.getUser("sub-in").getId();

            var response = memberClient.getMember(token, institutionId, targetUserId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-lost");
            String token = tokenHelper.issueAccessToken("sub-lost");

            var response = memberClient.getMember(token, 1L, 1L);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTargetUserNotMemberOfInstitution() {
            var targetInstitution =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("All Boys")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            var targetUser =
                    factory.newScenario()
                            .createUser("sub-stranger")
                            .createInstitution("Ferro")
                            .addMember("sub-stranger", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = targetInstitution.institution().getId();
            long strangerUserId = targetUser.getUser("sub-stranger").getId();

            var response = memberClient.getMember(token, institutionId, strangerUserId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // ---------------------------------------------------
    // = Endpoint: PATCH /institutions/id/members/userid =
    // ---------------------------------------------------

    @Nested
    class PatchInstitutionMemberTests {

        @Test
        void shouldReturn404_whenMemberDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-ok")
                            .createInstitution("Orsay")
                            .addMember("sub-ok", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-ok");
            var req = new UpdateInstitutionMemberRequest(InstitutionRole.MEMBER);
            var response =
                    memberClient.patchMember(token, scenario.institution().getId(), 99999L, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn400_whenRoleIsNull() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-null")
                            .createUser("sub-target")
                            .createInstitution("Nullstein")
                            .addMember("sub-null", InstitutionRole.ADMIN)
                            .addMember("sub-target", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-null");
            String json = "{\"role\": null}";
            var response =
                    memberClient.patchMemberRaw(
                            token,
                            scenario.institution().getId(),
                            scenario.getUser("sub-target").getId(),
                            json);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn409_whenPromotingMemberWithTeam() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-creator")
                            .createUser("sub-teamer")
                            .createInstitution("Conflict City")
                            .addMember("sub-creator", InstitutionRole.ADMIN)
                            .addMember("sub-teamer", InstitutionRole.MEMBER)
                            .createTeam("Alpha")
                            .addTeamMember("Alpha", "sub-teamer", 10, TeamRole.PLAYER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-creator");
            var req = new UpdateInstitutionMemberRequest(InstitutionRole.ADMIN);
            var response =
                    memberClient.patchMember(
                            token,
                            scenario.institution().getId(),
                            scenario.getUser("sub-teamer").getId(),
                            req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Nested
        class RoleChangeAuthorizationTests {

            private static Stream<Arguments> validTransitions() {
                return Stream.of(
                        // CREATOR puede promover MEMBER a ADMIN
                        Arguments.of(
                                InstitutionRole.CREATOR,
                                InstitutionRole.MEMBER,
                                InstitutionRole.ADMIN),

                        // CREATOR puede degradar ADMIN a MEMBER
                        Arguments.of(
                                InstitutionRole.CREATOR,
                                InstitutionRole.ADMIN,
                                InstitutionRole.MEMBER),

                        // ADMIN puede promover MEMBER a ADMIN
                        Arguments.of(
                                InstitutionRole.ADMIN,
                                InstitutionRole.MEMBER,
                                InstitutionRole.ADMIN));
            }

            private static Stream<Arguments> forbiddenTransitions() {
                return Stream.of(
                        // InstitutionRole.ADMIN no puede degradar InstitutionRole.ADMIN
                        Arguments.of(
                                InstitutionRole.ADMIN,
                                InstitutionRole.ADMIN,
                                InstitutionRole.MEMBER),

                        // Nadie puede promover a CREATOR
                        Arguments.of(
                                InstitutionRole.CREATOR,
                                InstitutionRole.MEMBER,
                                InstitutionRole.CREATOR),
                        Arguments.of(
                                InstitutionRole.CREATOR,
                                InstitutionRole.ADMIN,
                                InstitutionRole.CREATOR),
                        Arguments.of(
                                InstitutionRole.ADMIN,
                                InstitutionRole.MEMBER,
                                InstitutionRole.CREATOR),
                        Arguments.of(
                                InstitutionRole.ADMIN,
                                InstitutionRole.ADMIN,
                                InstitutionRole.CREATOR),

                        // Nadie puede degradar a CREATOR
                        Arguments.of(
                                InstitutionRole.CREATOR,
                                InstitutionRole.CREATOR,
                                InstitutionRole.MEMBER),
                        Arguments.of(
                                InstitutionRole.ADMIN,
                                InstitutionRole.CREATOR,
                                InstitutionRole.MEMBER));
            }

            @ParameterizedTest
            @MethodSource("validTransitions")
            void shouldAllowRoleChange_whenAuthorized_andPersistRoleChange(
                    InstitutionRole requesterRole,
                    InstitutionRole targetRole,
                    InstitutionRole newRole) {

                var scenario =
                        factory.newScenario()
                                .createUser("sub-requester")
                                .createUser("sub-target")
                                .createInstitution("Valid Role Change")
                                .addMember("sub-requester", requesterRole)
                                .addMember("sub-target", targetRole)
                                .build();

                var token = tokenHelper.issueAccessToken("sub-requester");
                var request = new UpdateInstitutionMemberRequest(newRole);
                var response =
                        memberClient.patchMember(
                                token,
                                scenario.institution().getId(),
                                scenario.getUser("sub-target").getId(),
                                request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                assertThat(response.getBody().getRole()).isEqualTo(newRole);

                var userId = scenario.getUser("sub-target").getId();
                var institutionId = scenario.institution().getId();

                assertThat(memberRepository.findByInstitutionIdAndUserId(institutionId, userId))
                        .isPresent();

                var member =
                        memberRepository.findByInstitutionIdAndUserId(institutionId, userId).get();
                assertThat(member.getRole()).isEqualTo(newRole);
            }

            @ParameterizedTest
            @MethodSource("forbiddenTransitions")
            void shouldRejectRoleChange_whenNotAllowed(
                    InstitutionRole requesterRole,
                    InstitutionRole targetRole,
                    InstitutionRole newRole) {

                var scenario =
                        factory.newScenario()
                                .createUser("sub-requester")
                                .createUser("sub-target")
                                .createInstitution("Forbidden Role Change")
                                .addMember("sub-requester", requesterRole)
                                .addMember("sub-target", targetRole)
                                .build();

                var token = tokenHelper.issueAccessToken("sub-requester");
                var request = new UpdateInstitutionMemberRequest(newRole);
                var response =
                        memberClient.patchMember(
                                token,
                                scenario.institution().getId(),
                                scenario.getUser("sub-target").getId(),
                                request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            }
        }
    }

    // ---------------------------------------------------
    // = Endpoint: DELETE /institutions/id/members/userid =
    // ---------------------------------------------------

    @Nested
    class DeleteMemberTests {

        static Stream<Arguments> validDeletionScenarios() {
            return Stream.of(
                    Arguments.of(
                            "sub-creator",
                            InstitutionRole.CREATOR,
                            "sub-admin",
                            InstitutionRole.ADMIN),
                    Arguments.of(
                            "sub-admin",
                            InstitutionRole.ADMIN,
                            "sub-member",
                            InstitutionRole.MEMBER));
        }

        @ParameterizedTest
        @MethodSource("validDeletionScenarios")
        void shouldReturn204_andDeleteMember_whenValid(
                String requesterSub,
                InstitutionRole requesterRole,
                String targetSub,
                InstitutionRole targetRole) {
            var scenario =
                    factory.newScenario()
                            .createUser(requesterSub)
                            .createUser(targetSub)
                            .createInstitution("Valid Delete")
                            .addMember(requesterSub, requesterRole)
                            .addMember(targetSub, targetRole)
                            .build();

            String token = tokenHelper.issueAccessToken(requesterSub);
            long institutionId = scenario.institution().getId();
            long targetId = scenario.getUser(targetSub).getId();

            assertThat(memberRepository.findByInstitutionIdAndUserId(institutionId, targetId))
                    .isPresent();

            var response = memberClient.deleteMember(token, institutionId, targetId);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

            assertThat(memberRepository.findByInstitutionIdAndUserId(institutionId, targetId))
                    .isEmpty();
        }

        static Stream<Arguments> forbiddenDeletionScenarios() {
            return Stream.of(
                    Arguments.of(
                            "sub-member",
                            InstitutionRole.MEMBER,
                            "sub-admin",
                            InstitutionRole.ADMIN),
                    Arguments.of(
                            "sub-member",
                            InstitutionRole.MEMBER,
                            "sub-creator",
                            InstitutionRole.CREATOR),
                    Arguments.of(
                            "sub-member",
                            InstitutionRole.MEMBER,
                            "sub-member2",
                            InstitutionRole.MEMBER),
                    Arguments.of(
                            "sub-admin",
                            InstitutionRole.ADMIN,
                            "sub-creator",
                            InstitutionRole.CREATOR),
                    Arguments.of(
                            "sub-admin",
                            InstitutionRole.ADMIN,
                            "sub-admin2",
                            InstitutionRole.ADMIN) // only creator can delete admin
                    );
        }

        @ParameterizedTest
        @MethodSource("forbiddenDeletionScenarios")
        void shouldReturn403_whenNotAuthorizedToDelete(
                String requesterSub,
                InstitutionRole requesterRole,
                String targetSub,
                InstitutionRole targetRole) {
            var scenario =
                    factory.newScenario()
                            .createUser(requesterSub)
                            .createUser(targetSub)
                            .createInstitution("Forbidden Delete")
                            .addMember(requesterSub, requesterRole)
                            .addMember(targetSub, targetRole)
                            .build();

            String token = tokenHelper.issueAccessToken(requesterSub);
            long institutionId = scenario.institution().getId();
            long targetId = scenario.getUser(targetSub).getId();

            var response = memberClient.deleteMember(token, institutionId, targetId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(memberRepository.findByInstitutionIdAndUserId(institutionId, targetId))
                    .isPresent();
        }

        @Test
        void shouldReturn404_whenTargetIsNotInInstitution() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-nonmember")
                            .createInstitution("Delete Not Found")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            var response =
                    memberClient.deleteMember(
                            token,
                            scenario.institution().getId(),
                            scenario.getUser("sub-nonmember").getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn409_whenMemberIsInTeam() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-creator")
                            .createUser("sub-member")
                            .createInstitution("Delete Conflict")
                            .addMember("sub-creator", InstitutionRole.CREATOR)
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .createTeam("Team A")
                            .addTeamMember("Team A", "sub-member", 10, TeamRole.PLAYER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-creator");
            long institutionId = scenario.institution().getId();
            long memberId = scenario.getUser("sub-member").getId();

            var response = memberClient.deleteMember(token, institutionId, memberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }
    }
}
