package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignPlayerRequest;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentDto;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentQuery;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AssignmentIntegrationTest extends IntegrationTestBase {

    @Autowired
    private AssignmentTestClient assignmentClient;

    @Autowired
    private AssignmentRepository assignmentRepository;

    private static final LocalDateTime FUTURE_DATETIME = LocalDateTime.now().plusDays(1);
    private static final LocalDateTime PAST_DATETIME = LocalDateTime.now().minusDays(1);
    private static final int MAX_ASSIGNMENTS = 16;

    // ---------------------------------------------------------------------------------------
    // = Endpoint: POST /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players =
    // ---------------------------------------------------------------------------------------

    @Nested
    class AssignPlayerToMatchTests {

        @Test
        void shouldReturn403_whenUserIsNotInstitutionAdmin() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("member")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .build();

            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Try to assign player as non-admin
            var assignRequest = new AssignPlayerRequest(playerId);
            var response = assignmentClient.assignPlayerToMatch(memberToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenUserIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                .createUser("outsider")
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .build();

            String outsiderToken = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Try to assign player as outsider
            var assignRequest = new AssignPlayerRequest(playerId);
            var response = assignmentClient.assignPlayerToMatch(outsiderToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn400_whenMatchIsInPast() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", PAST_DATETIME, "Test Location")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Try to assign player to past match - this should fail with 400
            var assignRequest = new AssignPlayerRequest(playerId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn400_whenPlayerIsNotTeamMember() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("nonMember")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("nonMember", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long nonMemberId = scenario.getUser("nonMember").getId();

            // Try to assign non-member player
            var assignRequest = new AssignPlayerRequest(nonMemberId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn409_whenPlayerAlreadyAssigned() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .createAssignment("Test Team", "Test Opponent", "player")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Verify assignment already exists
            assertThat(assignmentRepository.existsByMatchIdAndUserId(matchId, playerId)).isTrue();

            // Try to assign same player again
            var assignRequest = new AssignPlayerRequest(playerId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

            // Verify still only one assignment exists
            assertThat(assignmentRepository.findByMatchId(matchId, Pageable.unpaged())).hasSize(1);
        }

        @Test
        void shouldReturn409_whenMaxAssignedPlayersReached() {
            var builder = factory.newScenario()
                .createUser("admin")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team");

            // Create MAX_ASSIGNMENTS players and add them as team members
            for (int i = 1; i <= MAX_ASSIGNMENTS; i++) {
                builder.createUser("player" + i)
                       .addMember("player" + i, InstitutionRole.MEMBER)
                       .addTeamMember("Test Team", "player" + i, 10 + i, TeamRole.PLAYER);
            }

            // Extra member
            builder.createUser("extra")
                   .addMember("extra", InstitutionRole.MEMBER)
                   .addTeamMember("Test Team", "extra", MAX_ASSIGNMENTS + 1, TeamRole.PLAYER);

            builder.createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location");
            var scenario = builder.build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();

            // Assign first MAX_ASSIGNMENT players
            for (int i = 1; i <= MAX_ASSIGNMENTS; i++) {
                long playerId = scenario.getUser("player" + i).getId();
                var assignRequest = new AssignPlayerRequest(playerId);
                var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            }

            // Try to assign extra player
            long playerExtraId = scenario.getUser("extra").getId();
            var assignRequest = new AssignPlayerRequest(playerExtraId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        void shouldReturn201_andAssignPlayer_whenValidRequest() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Verify no assignments exist initially
            assertThat(assignmentRepository.findByMatchId(matchId, Pageable.unpaged())).isEmpty();

            // Assign player
            var assignRequest = new AssignPlayerRequest(playerId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getMatchId()).isEqualTo(matchId);
            assertThat(response.getBody().getUserId()).isEqualTo(playerId);

            // Verify assignment was created in database
            var assignments = assignmentRepository.findByMatchId(matchId, Pageable.unpaged());
            assertThat(assignments).hasSize(1);
            var assignment = assignments.getContent().getFirst();
            assertThat(assignment.getMatch().getId()).isEqualTo(matchId);
            assertThat(assignment.getUser().getId()).isEqualTo(playerId);
        }
    }

    // ---------------------------------------------------------------------------------------
    // = Request Validation Tests for POST /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players =
    // ---------------------------------------------------------------------------------------

    @Nested
    class AssignPlayerRequestValidationTests {

        @Test
        void shouldReturn400_whenPlayerIdIsNull() {
            var request = new AssignPlayerRequest(null);
            assertBadRequest(request);
        }

        @Test
        void shouldReturn400_whenPlayerIdIsNegative() {
            var request = new AssignPlayerRequest(-1L);
            assertBadRequest(request);
        }

        @Test
        void shouldReturn400_whenPlayerIdIsZero() {
            var request = new AssignPlayerRequest(0L);
            assertBadRequest(request);
        }

        private void assertBadRequest(AssignPlayerRequest request) {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                    .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();

            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, request);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }

    // --------------------------------------------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players =
    // --------------------------------------------------------------------------------------

    @Nested
    class GetMatchPlayersTests {

        @Test
        void shouldReturn404_whenUserIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                .createUser("outsider")
                .createUser("admin")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .build();

            String outsiderToken = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();

            // Try to get players as outsider - expect 404
            var response = assignmentClient.getMatchPlayersRaw(outsiderToken, institutionId, teamId, matchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn200_andListAssignedPlayers_whenUserIsInstitutionMember() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player1")
                .createUser("player2")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player1", InstitutionRole.MEMBER)
                .addMember("player2", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player1", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "player2", 20, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .createAssignment("Test Team", "Test Opponent", "player1")
                .createAssignment("Test Team", "Test Opponent", "player2")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long player1Id = scenario.getUser("player1").getId();
            long player2Id = scenario.getUser("player2").getId();

            // Verify assignments exist in database
            assertThat(assignmentRepository.findByMatchId(matchId, Pageable.unpaged())).hasSize(2);
            assertThat(assignmentRepository.existsByMatchIdAndUserId(matchId, player1Id)).isTrue();
            assertThat(assignmentRepository.existsByMatchIdAndUserId(matchId, player2Id)).isTrue();

            // Get assigned players using the new Slice endpoint
            AssignmentQuery query = new AssignmentQuery();
            Pageable pageable = PageRequest.of(0, 20);
            var response = assignmentClient.getMatchPlayers(adminToken, institutionId, teamId, matchId, query, pageable);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).hasSize(2);

            // Verify both players are in the response
            var playerIds = response.getBody().content().stream()
                .map(AssignmentDto::getUserId)
                .toList();
            assertThat(playerIds).contains(player1Id, player2Id);
        }

        @Test
        void shouldReturn200_andSupportPaging_whenUsingSliceEndpoint() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player1")
                .createUser("player2")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player1", InstitutionRole.MEMBER)
                .addMember("player2", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player1", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "player2", 20, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .createAssignment("Test Team", "Test Opponent", "player1")
                .createAssignment("Test Team", "Test Opponent", "player2")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();

            // Test paging with page size 1
            AssignmentQuery query = new AssignmentQuery();
            Pageable pageable = PageRequest.of(0, 1);

            var response = assignmentClient.getMatchPlayers(adminToken, institutionId, teamId, matchId, query, pageable);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).hasSize(1);
            assertThat(response.getBody().size()).isEqualTo(1);
            assertThat(response.getBody().number()).isEqualTo(0);
        }

        @Test
        void shouldReturn200_andSupportUserFiltering_whenUsingSliceEndpoint() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player1")
                .createUser("player2")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player1", InstitutionRole.MEMBER)
                .addMember("player2", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player1", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "player2", 20, TeamRole.PLAYER)
                .addTeamMember("Test Team", "admin", 30, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .createAssignment("Test Team", "Test Opponent", "player1")
                .createAssignment("Test Team", "Test Opponent", "player2")
                .createAssignment("Test Team", "Test Opponent", "admin")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long adminId = scenario.getUser("admin").getId();

            // Test filtering by admin's own assignments
            AssignmentQuery query = new AssignmentQuery(adminId);
            Pageable pageable = PageRequest.of(0, 20);

            var response = assignmentClient.getMatchPlayers(adminToken, institutionId, teamId, matchId, query, pageable);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).hasSize(1);
            assertThat(response.getBody().content().getFirst().getUserId()).isEqualTo(adminId);
        }
    }

    // -------------------------------------------------------------------------------------------
    // = Endpoint: DELETE /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players/{playerId} =
    // -------------------------------------------------------------------------------------------

    @Nested
    class RemovePlayerFromMatchTests {

        @Test
        void shouldReturn403_whenUserIsNotInstitutionAdmin() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("member")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .createAssignment("Test Team", "Test Opponent", "player")
                .build();

            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Try to remove player as non-admin
            var response = assignmentClient.removePlayerFromMatch(memberToken, institutionId, teamId, matchId, playerId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenUserIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                .createUser("outsider")
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .createAssignment("Test Team", "Test Opponent", "player")
                .build();

            String outsiderToken = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Try to remove player as outsider
            var response = assignmentClient.removePlayerFromMatch(outsiderToken, institutionId, teamId, matchId, playerId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn400_whenMatchIsInPast() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", PAST_DATETIME, "Test Location")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Try to assign player to past match - this should fail with 400
            var assignRequest = new AssignPlayerRequest(playerId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn400_whenPlayerNotAssigned() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Try to remove player who is not assigned - this should fail with 400
            var response = assignmentClient.removePlayerFromMatch(adminToken, institutionId, teamId, matchId, playerId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn204_andRemovePlayer_whenValidRequest() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("player", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .createMatch("Test Team", "Test Opponent", FUTURE_DATETIME, "Test Location")
                .createAssignment("Test Team", "Test Opponent", "player")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long matchId = scenario.matches().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Verify assignment exists initially
            assertThat(assignmentRepository.findByMatchId(matchId, Pageable.unpaged())).hasSize(1);
            assertThat(assignmentRepository.existsByMatchIdAndUserId(matchId, playerId)).isTrue();

            // Remove player
            var response = assignmentClient.removePlayerFromMatch(adminToken, institutionId, teamId, matchId, playerId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

            // Verify assignment was removed from database
            assertThat(assignmentRepository.findByMatchId(matchId, Pageable.unpaged())).isEmpty();
            assertThat(assignmentRepository.existsByMatchIdAndUserId(matchId, playerId)).isFalse();

            // Verify player is no longer assigned via API
            AssignmentQuery query = new AssignmentQuery();
            Pageable pageable = PageRequest.of(0, 20);
            var getResponse = assignmentClient.getMatchPlayers(adminToken, institutionId, teamId, matchId, query, pageable);
            assertThat(getResponse.getBody().content()).isEmpty();
        }
    }
}
