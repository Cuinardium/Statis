package ar.edu.itba.pf.statis.team.membership;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

/** TeamMemberIntegrationTest */
public class TeamMemberIntegrationTest extends IntegrationTestBase {

    @Autowired
    private TeamMemberTestClient memberClient;
    @Autowired
    private TeamMemberRepository memberRepository;

    // ----------------------------------------------------
    // = Endpoint GET: /institutions/id/team/teamId/members
    // ----------------------------------------------------

    @Nested
    class GetTeamMembersTests {

        @Test
        void shouldReturn200_andMembers_whenUserIsInstitutionMember() {
            var scenario = factory.newScenario()
                    .createUser("sub")
                    .createUser("sub2")
                    .createInstitution("Get team members")
                    .addMember("sub", InstitutionRole.MEMBER)
                    .addMember("sub2", InstitutionRole.MEMBER)
                    .createTeam("Team")
                    .addTeamMember("Team", "sub2", 8, TeamRole.PLAYER)
                    .build();

            String token = tokenHelper.issueAccessToken("sub");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var response = memberClient.getMembers(token, institutionId, teamId, "?size=20");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().content()).hasSize(1);
            var member = response.getBody().content().getFirst();
            assertThat(member.getUserId()).isEqualTo(scenario.getUser("sub2").getId());
            assertThat(member.getTeamId()).isEqualTo(teamId);
            assertThat(member.getShirtNumber()).isEqualTo(8);
            assertThat(member.getTeamRole()).isEqualTo(TeamRole.PLAYER);
        }

        @Test
        void shouldReturn404_whenUserIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                    .createUser("sub")
                    .createUser("non-member")
                    .createInstitution("Not member")
                    .addMember("sub", InstitutionRole.MEMBER)
                    .createTeam("Team")
                    .build();

            String token = tokenHelper.issueAccessToken("non-member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var response = memberClient.getMembers(token, institutionId, teamId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserIsNotTeamInstitutionMember() {
            var institution1 = factory.newScenario()
                    .createUser("member")
                    .createInstitution("1")
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Team")
                    .addTeamMember("Team", "member", 10, TeamRole.PLAYER)
                    .build();

            var institution2 = factory.newScenario()
                    .createUser("non-member")
                    .createInstitution("2")
                    .addMember("non-member", InstitutionRole.MEMBER)
                    .build();

            String token = tokenHelper.issueAccessToken("non-member");

            long institutionId = institution2.institution().getId();
            long teamId = institution1.teams().getFirst().getId();

            var response = memberClient.getMembers(token, institutionId, teamId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("member")
                    .createInstitution("Goethe")
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("primera")
                    .build();

            var teamId = scenario.teams().getFirst().getId() + 1;
            var institutionId = scenario.institution().getId();

            var token = tokenHelper.issueAccessToken("member");
            var response = memberClient.getMembers(token, institutionId, teamId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("member")
                    .createInstitution("1")
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Team")
                    .addTeamMember("Team", "member", 10, TeamRole.PLAYER)
                    .build();

            String token = tokenHelper.issueAccessToken("member");

            long institutionId = scenario.institution().getId() + 1;
            long teamId = scenario.teams().getFirst().getId();

            var response = memberClient.getMembers(token, institutionId, teamId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Paging {

            String token;
            long institutionId;
            long teamId;

            @BeforeEach
            void setup() {
                var builder = factory.newScenario()
                        .createUser("sub-paging")
                        .createInstitution("Juventud de Villa María")
                        .addMember("sub-paging", InstitutionRole.ADMIN)
                        .createTeam("Primera");

                for (int i = 1; i <= 5; i++) {
                    String sub = "sub-" + i;
                    builder.createUser(sub, "user" + i + "@mail.com")
                            .addMember(sub, InstitutionRole.MEMBER)
                            .addTeamMember("Primera", sub, 10 + i, TeamRole.PLAYER);
                }

                var scenario = builder.build();
                token = tokenHelper.issueAccessToken("sub-paging");
                institutionId = scenario.institution().getId();
                teamId = scenario.teams().getFirst().getId();
            }

            @Test
            void shouldReturnFirstPage_withCorrectFlagsAndContent() {
                var response = memberClient.getPage(token, institutionId, teamId, 0, 3);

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
                var response = memberClient.getPage(token, institutionId, teamId, 1, 3);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).hasSize(2); // 5 total members
                assertThat(slice.first()).isFalse();
                assertThat(slice.last()).isTrue();
                assertThat(slice.empty()).isFalse();
            }

            @Test
            void shouldReturnEmptySlice_whenPageOutOfRange() {
                var response = memberClient.getPage(token, institutionId, teamId, 5, 3);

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

    // -------------------------------------------------
    // = Endpoint: POST /institutions/{institutionId}/teams/{teamId}/members
    // -------------------------------------------------

    @Nested
    class AddTeamMemberTests {

        @Test
        void shouldReturn201_andPersistChange_whenAdminAddsValidMember() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("member")
                    .createInstitution("Excursionistas")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var memberId = scenario.getUser("member").getId();
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();

            var request = new CreateTeamMemberRequest(memberId, 10, TeamRole.PLAYER);

            var response = memberClient.post(token, institutionId, teamId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            var body = response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getUserId()).isEqualTo(scenario.getUser("member").getId());
            assertThat(body.getShirtNumber()).isEqualTo(10);
            assertThat(body.getTeamRole()).isEqualTo(TeamRole.PLAYER);

            assertThat(memberRepository.findByTeamIdAndUserId(teamId, memberId)).isPresent();
            var membership = memberRepository.findByTeamIdAndUserId(teamId, memberId).get();
            assertThat(membership.getTeam().getId()).isEqualTo(teamId);
            assertThat(membership.getUser().getId()).isEqualTo(memberId);
            assertThat(membership.getShirtNumber()).isEqualTo(10);
            assertThat(membership.getTeamRole()).isEqualTo(TeamRole.PLAYER);
        }

        @Test
        void shouldReturn403_whenUserIsNotAdmin() {
            var scenario = factory.newScenario()
                    .createUser("member")
                    .createUser("target")
                    .createInstitution("Atlas")
                    .addMember("member", InstitutionRole.MEMBER)
                    .addMember("target", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .build();

            var token = tokenHelper.issueAccessToken("member");
            var request = new CreateTeamMemberRequest(
                    scenario.getUser("target").getId(), 7, TeamRole.PLAYER);

            var response = memberClient.post(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("admin").build().getUser("admin");

            var token = tokenHelper.issueAccessToken("admin");
            var request = new CreateTeamMemberRequest(1L, 10, TeamRole.PLAYER);

            var response = memberClient.post(token, 9999L, 8888L, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("user")
                    .createInstitution("Liniers")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("user", InstitutionRole.MEMBER)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var request = new CreateTeamMemberRequest(
                    scenario.getUser("user").getId(), 10, TeamRole.PLAYER);

            var response = memberClient.post(token, scenario.institution().getId(), 9999L, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("San Martín")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Reserva")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var request = new CreateTeamMemberRequest(9999L, 10, TeamRole.PLAYER);

            var response = memberClient.post(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("outsider")
                    .createInstitution("San Telmo")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Primera")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var request = new CreateTeamMemberRequest(
                    scenario.getUser("outsider").getId(), 10, TeamRole.PLAYER);

            var response = memberClient.post(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn409_whenUserAlreadyInTeam() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("player")
                    .createInstitution("Berazategui")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .addTeamMember("Primera", "player", 9, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var request = new CreateTeamMemberRequest(
                    scenario.getUser("player").getId(), 9, TeamRole.PLAYER);

            var response = memberClient.post(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        void shouldReturn409_whenUserIsInstitutionAdmin() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("otherAdmin")
                    .createInstitution("Muñiz")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("otherAdmin", InstitutionRole.ADMIN)
                    .createTeam("Primera")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var request = new CreateTeamMemberRequest(
                    scenario.getUser("otherAdmin").getId(), 8, TeamRole.PLAYER);

            var response = memberClient.post(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        void shouldAllowSameUserInMultipleTeams() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("player")
                    .createInstitution("Berazategui")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .addTeamMember("Primera", "player", 10, TeamRole.GOALKEEPER)
                    .createTeam("Reserva")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var userId = scenario.getUser("player").getId();
            var institutionId = scenario.institution().getId();

            var reservaId = scenario.teams().get(1).getId();

            var request = new CreateTeamMemberRequest(userId, 10, TeamRole.GOALKEEPER);

            var response = memberClient.post(token, institutionId, reservaId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);

            assertThat(response.getBody().getTeamId()).isEqualTo(reservaId);
        }
    }

    @Nested
    class Validation {

        @Test
        void shouldReturn400_whenUserIdIsNegative() {
            var dto = new CreateTeamMemberRequest(-1L, 10, TeamRole.PLAYER);
            assertBadRequest(dto);
        }

        @Test
        void shouldReturn400_whenShirtNumberIsNegative() {
            var dto = new CreateTeamMemberRequest(1L, -5, TeamRole.PLAYER);
            assertBadRequest(dto);
        }

        @Test
        void shouldReturn400_whenShirtNumberIsZero() {
            var dto = new CreateTeamMemberRequest(1L, 0, TeamRole.PLAYER);
            assertBadRequest(dto);
        }

        @Test
        void shouldReturn400_whenShirtNumberIsGreaterThan99() {
            var dto = new CreateTeamMemberRequest(1L, 100, TeamRole.PLAYER);
            assertBadRequest(dto);
        }

        @Test
        void shouldReturn400_whenRoleIsNull() {
            var dto = new CreateTeamMemberRequest(1L, 10, null);
            assertBadRequest(dto);
        }

        @Test
        void shouldReturn400_whenAllFieldsAreInvalid() {
            var dto = new CreateTeamMemberRequest(-99L, -2, null);
            assertBadRequest(dto);
        }

        private void assertBadRequest(CreateTeamMemberRequest request) {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Midland")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Primera")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");

            var response = memberClient.post(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }

    // ------------------------------------------------------------------
    // = Endpoint: GET
    // /institutions/{institutionId}/teams/{teamId}/members/{memberId}
    // ------------------------------------------------------------------

    @Nested
    class GetTeamMember {

        @Test
        void shouldReturn200_whenTeamMemberExistsAndRequesterIsInstitutionMember() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("member")
                    .createInstitution("Nueva Chicago")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .addTeamMember("Primera", "member", 9, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();
            var memberId = scenario.getUser("member").getId();

            var response = memberClient.getById(token, institutionId, teamId, memberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getUserId())
                    .isEqualTo(scenario.getUser("member").getId());
        }

        @Test
        void shouldReturn404_whenTeamMemberDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Atlanta")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Reserva")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();
            long nonExistentMemberId = 999L;

            var response = memberClient.getById(token, institutionId, teamId, nonExistentMemberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Morón")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var institutionId = scenario.institution().getId();
            long nonExistentTeamId = 999L;
            long memberId = 1L;

            var response = memberClient.getById(token, institutionId, nonExistentTeamId, memberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("admin").build().getUser("admin");

            var token = tokenHelper.issueAccessToken("admin");

            long nonExistentInstitutionId = 999L;
            long teamId = 1L;
            long memberId = 1L;

            var response = memberClient.getById(token, nonExistentInstitutionId, teamId, memberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenRequesterIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("stranger")
                    .createUser("player")
                    .createInstitution("All Boys")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .addTeamMember("Primera", "player", 10, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("stranger");
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();
            var memberId = scenario.getUser("player").getId();

            var response = memberClient.getById(token, institutionId, teamId, memberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // --------------------------------------------------------------------
    // = ENDPOINT: PUT
    // /institutions/{institutionId}/teams/{teamId}/members/{memberId}
    // --------------------------------------------------------------------

    @Nested
    class UpdateTeamMember {

        @Test
        void shouldReturn200_andUpdateTeamMember_whenAdminAndValidRequest() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("player")
                    .createInstitution("Excursionistas")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Reserva")
                    .addTeamMember("Reserva", "player", 10, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();
            var memberId = scenario.getUser("player").getId();

            var request = new UpdateTeamMemberRequest(5);

            var response = memberClient.put(token, institutionId, teamId, memberId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getShirtNumber()).isEqualTo(5);

            assertThat(memberRepository.findByTeamIdAndUserId(teamId, memberId)).isPresent();
            assertThat(
                    memberRepository
                            .findByTeamIdAndUserId(teamId, memberId)
                            .get()
                            .getShirtNumber())
                    .isEqualTo(5);
        }

        @Test
        void shouldReturn400_whenInvalidShirtNumber() {
            factory.newScenario().createUser("admin").build();
            var token = tokenHelper.issueAccessToken("admin");
            var request = new UpdateTeamMemberRequest(0); // not positive

            var response = memberClient.put(token, 1L, 1L, 1L, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn403_whenNotInstitutionAdmin() {
            var scenario = factory.newScenario()
                    .createUser("member")
                    .createUser("player")
                    .createInstitution("San Telmo")
                    .addMember("member", InstitutionRole.MEMBER)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("C")
                    .addTeamMember("C", "player", 99, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("member");
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();
            var memberId = scenario.getUser("player").getId();

            var request = new UpdateTeamMemberRequest(20);

            var response = memberClient.put(token, institutionId, teamId, memberId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenTeamMemberDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Victoriano Arenas")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("B")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");

            var response = memberClient.put(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    999L,
                    new UpdateTeamMemberRequest(8));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Sacachispas")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");

            var response = memberClient.put(
                    token,
                    scenario.institution().getId(),
                    999L,
                    1L,
                    new UpdateTeamMemberRequest(10));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            var token = tokenHelper.issueAccessToken("admin");

            var response = memberClient.put(token, 999L, 1L, 1L, new UpdateTeamMemberRequest(7));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenRequesterIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                    .createUser("stranger")
                    .createUser("admin")
                    .createUser("player")
                    .createInstitution("Colegiales")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .addTeamMember("Primera", "player", 11, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("stranger");
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();
            var memberId = scenario.getUser("player").getId();

            var response = memberClient.put(
                    token,
                    institutionId,
                    teamId,
                    memberId,
                    new UpdateTeamMemberRequest(12));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // ---------------------------------------------------------------
    // = ENDPOINT: DELETE
    // /institutions/{institutionId}/teams/{teamId}/members/{memberId}
    // ---------------------------------------------------------------

    @Nested
    class DeleteTeamMember {

        @Test
        void shouldReturn204_andDeleteMember_whenAdminAndValid() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("player")
                    .createInstitution("Argentino de Quilmes")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Reserva")
                    .addTeamMember("Reserva", "player", 7, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");
            var institutionId = scenario.institution().getId();
            var teamId = scenario.teams().getFirst().getId();
            var memberId = scenario.teamMembers().getFirst().getId().getUserId();

            assertThat(memberRepository.findByTeamIdAndUserId(teamId, memberId)).isPresent();

            var response = memberClient.delete(token, institutionId, teamId, memberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
            assertThat(memberRepository.findByTeamIdAndUserId(teamId, memberId)).isEmpty();
        }

        @Test
        void shouldReturn403_whenRequesterIsNotAdmin() {
            var scenario = factory.newScenario()
                    .createUser("member")
                    .createUser("player")
                    .createInstitution("Atlas")
                    .addMember("member", InstitutionRole.MEMBER)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Primera")
                    .addTeamMember("Primera", "player", 9, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("member");
            var response = memberClient.delete(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    scenario.teamMembers().getFirst().getId().getUserId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenTeamMemberDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Victoriano Arenas")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Primera")
                    .build();

            var token = tokenHelper.issueAccessToken("admin");

            var response = memberClient.delete(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    999L); // nonexistent team member

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Yupanqui")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .build();

            var token = tokenHelper.issueAccessToken("admin");

            var response = memberClient.delete(token, scenario.institution().getId(), 999L, 1L);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            var token = tokenHelper.issueAccessToken("admin");

            var response = memberClient.delete(token, 999L, 1L, 1L);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenRequesterIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                    .createUser("stranger")
                    .createUser("admin")
                    .createUser("player")
                    .createInstitution("Cañuelas")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("player", InstitutionRole.MEMBER)
                    .createTeam("Juveniles")
                    .addTeamMember("Juveniles", "player", 12, TeamRole.PLAYER)
                    .build();

            var token = tokenHelper.issueAccessToken("stranger");

            var response = memberClient.delete(
                    token,
                    scenario.institution().getId(),
                    scenario.teams().getFirst().getId(),
                    scenario.teamMembers().getFirst().getId().getUserId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }
}
