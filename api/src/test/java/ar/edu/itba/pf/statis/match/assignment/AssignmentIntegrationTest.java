package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignPlayerRequest;
import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentDto;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentResponseDto;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AssignmentIntegrationTest extends IntegrationTestBase {

    @Autowired
    private AssignmentTestClient assignmentClient;

    private static final LocalDateTime FUTURE_DATETIME = LocalDateTime.now().plusDays(1);
    private static final LocalDateTime PAST_DATETIME = LocalDateTime.now().minusDays(1);

    // ---------------------------------------------------------------------------------------
    // = Endpoint: POST /institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players =
    // ---------------------------------------------------------------------------------------

    @Nested
    class AssignPlayerToMatchTests {

        @Test
        void shouldReturn403_whenUserIsNotInstitutionAdmin() {
            var scenario = factory.newScenario()
                .createUser("member")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .build();

            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(memberToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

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
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            String outsiderToken = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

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
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a past match
            var createRequest = new CreateMatchRequest("Test Opponent", PAST_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Try to assign player to past match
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
                .createTeam("Test Team")
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long nonMemberId = scenario.getUser("nonMember").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Try to assign non-member player
            var assignRequest = new AssignPlayerRequest(nonMemberId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn400_whenPlayerAlreadyAssigned() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Assign player first time
            var assignRequest = new AssignPlayerRequest(playerId);
            var firstResponse = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);
            assertThat(firstResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

            // Try to assign same player again
            var secondResponse = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);
            assertThat(secondResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn201_andAssignPlayer_whenValidRequest() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Assign player
            var assignRequest = new AssignPlayerRequest(playerId);
            var response = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getMatchId()).isEqualTo(matchId);
            assertThat(response.getBody().getUserId()).isEqualTo(playerId);
            assertThat(response.getBody().getMessage()).isEqualTo("Player assigned successfully");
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
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            String outsiderToken = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Try to get players as outsider
            var response = assignmentClient.getMatchPlayers(outsiderToken, institutionId, teamId, matchId);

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
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player1", 10, TeamRole.PLAYER)
                .addTeamMember("Test Team", "player2", 20, TeamRole.PLAYER)
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long player1Id = scenario.getUser("player1").getId();
            long player2Id = scenario.getUser("player2").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Assign both players
            var assignRequest1 = new AssignPlayerRequest(player1Id);
            var assignRequest2 = new AssignPlayerRequest(player2Id);
            assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest1);
            assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest2);

            // Get assigned players
            var response = assignmentClient.getMatchPlayers(adminToken, institutionId, teamId, matchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).hasSize(2);

            // Verify both players are in the response
            var playerIds = response.getBody().stream()
                .map(AssignmentDto::getUserId)
                .toList();
            assertThat(playerIds).contains(player1Id, player2Id);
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
                .createUser("member")
                .createUser("player")
                .createInstitution("Test Institution")
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .build();

            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(memberToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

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
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            String outsiderToken = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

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
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a past match
            var createRequest = new CreateMatchRequest("Test Opponent", PAST_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Try to remove player from past match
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
                .createTeam("Test Team")
                .addTeamMember("Test Team", "player", 10, TeamRole.PLAYER)
                .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long playerId = scenario.getUser("player").getId();

            // Create a future match
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = assignmentClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            // Assign player first
            var assignRequest = new AssignPlayerRequest(playerId);
            var assignResponse = assignmentClient.assignPlayerToMatch(adminToken, institutionId, teamId, matchId, assignRequest);
            assertThat(assignResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

            // Remove player
            var response = assignmentClient.removePlayerFromMatch(adminToken, institutionId, teamId, matchId, playerId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

            // Verify player is no longer assigned
            var getResponse = assignmentClient.getMatchPlayers(adminToken, institutionId, teamId, matchId);
            assertThat(getResponse.getBody()).isEmpty();
        }
    }
}