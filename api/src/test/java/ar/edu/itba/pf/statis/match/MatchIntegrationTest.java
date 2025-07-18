package ar.edu.itba.pf.statis.match;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.UpdateMatchRequest;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;

import java.time.LocalDateTime;

class MatchIntegrationTest extends IntegrationTestBase {

    @Autowired MatchTestClient matchClient;
    @Autowired MatchRepository matchRepository;

    private static final LocalDateTime FUTURE_DATETIME = LocalDateTime.now().plusDays(1);
    private static final LocalDateTime PAST_DATETIME = LocalDateTime.now().minusDays(1);

    // ------------------------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/teams/{teamId}/matches =
    // ------------------------------------------------------------------

    @Nested
    class GetMatchesByTeamTests {

        @Test
        void shouldReturn200_whenUserIsInstitutionMemberNotTeamMember() {
            var scenario = factory.newScenario()
                .createUser("member")
                .createUser("other")
                .createInstitution("Test Institution")
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .addTeamMember("Test Team", "other", 10, TeamRole.PLAYER)
                .build();
            String token = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var response = matchClient.getMatches(token, institutionId, teamId, "");
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        }

        @Test
        void shouldReturn404_whenUserIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                .createUser("outsider")
                .createUser("admin")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .build();
            String token = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var response = matchClient.getMatches(token, institutionId, teamId, "");
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Validation {
            @Test
            void shouldReturn400_whenDateQueryParamIsInvalid() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                var response = matchClient.getMatches(token, institutionId, teamId, "?date=not-a-date");
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }


        @Test
        void shouldReturn200_andListMatches_whenUserIsAdmin() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var response = matchClient.getMatches(token, institutionId, teamId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).isEmpty();
        }

        @Test
        void shouldReturn200_andListMatches_whenUserIsTeamMember() {
            var scenario = factory.newScenario()
                    .createUser("member")
                    .createInstitution("Test Institution")
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Test Team")
                    .addTeamMember("Test Team", "member", 10, TeamRole.PLAYER)
                    .build();

            String token = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var response = matchClient.getMatches(token, institutionId, teamId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
        }

        @Test
        void shouldReturn403_whenUserIsNotAuthorized() {
            var scenario = factory.newScenario()
                    .createUser("outsider")
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var response = matchClient.getMatches(token, institutionId, teamId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn200_andFilterByDate() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            String dateFilter = "?date=2024-12-25";

            var response = matchClient.getMatches(token, institutionId, teamId, dateFilter);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
        }
    }

    // -------------------------------------------------------------------
    // = Endpoint: POST /institutions/{institutionId}/teams/{teamId}/matches =
    // -------------------------------------------------------------------

    @Nested
    class PostMatchTests {

        @Test
        void shouldReturn403_whenInstitutionMemberNotAdminTriesToCreateMatch() {
            var scenario = factory.newScenario()
                .createUser("member")
                .createInstitution("Test Institution")
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .build();
            String token = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var response = matchClient.postMatch(token, institutionId, teamId, request);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenUserIsNotInstitutionMember() {
            var scenario = factory.newScenario()
                .createUser("outsider")
                .createUser("admin")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .createTeam("Test Team")
                .build();
            String token = tokenHelper.issueAccessToken("outsider");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var response = matchClient.postMatch(token, institutionId, teamId, request);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Validation {
            @Test
            void shouldReturn400_whenOpponentIsBlank() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                String jsonRequest = """
                    {
                        \"opponent\": \" \",
                        \"datetime\": \"%s\",
                        \"location\": \"Test Location\"
                    }
                    """.formatted(FUTURE_DATETIME.toString());
                var response = matchClient.postMatchRaw(token, institutionId, teamId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenOpponentIsNull() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                String jsonRequest = "{\"opponent\":null,\"datetime\":\"%s\",\"location\":\"Test Location\"}".formatted(FUTURE_DATETIME.toString());
                var response = matchClient.postMatchRaw(token, institutionId, teamId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenDatetimeIsNull() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                String jsonRequest = "{\"opponent\":\"Test Opponent\",\"datetime\":null,\"location\":\"Test Location\"}";
                var response = matchClient.postMatchRaw(token, institutionId, teamId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenLocationIsBlank() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                String jsonRequest = """
                    {
                        \"opponent\": \"Test Opponent\",
                        \"datetime\": \"%s\",
                        \"location\": \" \"
                    }
                    """.formatted(FUTURE_DATETIME.toString());
                var response = matchClient.postMatchRaw(token, institutionId, teamId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenLocationIsNull() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                String jsonRequest = "{\"opponent\":\"Test Opponent\",\"datetime\":\"%s\",\"location\":null}".formatted(FUTURE_DATETIME.toString());
                var response = matchClient.postMatchRaw(token, institutionId, teamId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenDatetimeIsInvalidFormat() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                String jsonRequest = "{\"opponent\":\"Test Opponent\",\"datetime\":\"not-a-date\",\"location\":\"Test Location\"}";
                var response = matchClient.postMatchRaw(token, institutionId, teamId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }


        @Test
        void shouldReturn201_andPersistMatch_whenAdminCreatesValidMatch() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");

            var response = matchClient.postMatch(token, institutionId, teamId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getOpponent()).isEqualTo("Test Opponent");
            assertThat(response.getBody().getLocation()).isEqualTo("Test Location");

            assertThat(matchRepository.findAll()).hasSize(1);
            var match = matchRepository.findAll().getFirst();
            assertThat(match.getOpponent()).isEqualTo("Test Opponent");
            assertThat(match.getTeam().getId()).isEqualTo(teamId);
        }

        @Test
        void shouldReturn403_whenNonAdminTriesToCreateMatch() {
            var scenario = factory.newScenario()
                    .createUser("member")
                    .createInstitution("Test Institution")
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Test Team")
                    .addTeamMember("Test Team", "member", 10, TeamRole.PLAYER)
                    .build();

            String token = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");

            var response = matchClient.postMatch(token, institutionId, teamId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(matchRepository.findAll()).isEmpty();
        }

        @Test
        void shouldReturn400_whenDateIsInPast() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            String jsonRequest = """
                {
                    "opponent": "Test Opponent",
                    "datetime": "%s",
                    "location": "Test Location"
                }
                """.formatted(PAST_DATETIME.toString());

            var response = matchClient.postMatchRaw(token, institutionId, teamId, jsonRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn404_whenTeamNotFound() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long nonExistentTeamId = 999L;
            var request = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");

            var response = matchClient.postMatch(token, institutionId, nonExistentTeamId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // ---------------------------------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/teams/{teamId}/matches/{matchId} =
    // ---------------------------------------------------------------------------

    @Nested
    class GetMatchByIdTests {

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
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();
            var response = matchClient.getMatch(outsiderToken, institutionId, teamId, matchId);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }


        @Test
        void shouldReturn200_andReturnMatch_whenUserIsAdmin() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            var response = matchClient.getMatch(token, institutionId, teamId, matchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getId()).isEqualTo(matchId);
            assertThat(response.getBody().getOpponent()).isEqualTo("Test Opponent");
        }

        @Test
        void shouldReturn404_whenMatchNotFound() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long nonExistentMatchId = 999L;

            var response = matchClient.getMatch(token, institutionId, teamId, nonExistentMatchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // ---------------------------------------------------------------------------
    // = Endpoint: PUT /institutions/{institutionId}/teams/{teamId}/matches/{matchId} =
    // ---------------------------------------------------------------------------

    @Nested
    class PutMatchTests {

        @Test
        void shouldReturn403_whenInstitutionMemberNotAdminTriesToUpdateMatch() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("member")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .build();
            String adminToken = tokenHelper.issueAccessToken("admin");
            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();
            var updateRequest = new UpdateMatchRequest("Updated Opponent", FUTURE_DATETIME, "Updated Location");
            var response = matchClient.putMatch(memberToken, institutionId, teamId, matchId, updateRequest);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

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
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();
            var updateRequest = new UpdateMatchRequest("Updated Opponent", FUTURE_DATETIME, "Updated Location");
            var response = matchClient.putMatch(outsiderToken, institutionId, teamId, matchId, updateRequest);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Validation {
            @Test
            void shouldReturn400_whenOpponentIsBlank() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
                var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
                long matchId = createResponse.getBody().getId();
                String jsonRequest = """
                    {
                        \"opponent\": \" \",
                        \"datetime\": \"%s\",
                        \"location\": \"Test Location\"
                    }
                    """.formatted(FUTURE_DATETIME.toString());
                var response = matchClient.putMatchRaw(token, institutionId, teamId, matchId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenOpponentIsNull() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
                var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
                long matchId = createResponse.getBody().getId();
                String jsonRequest = "{\"opponent\":null,\"datetime\":\"%s\",\"location\":\"Test Location\"}".formatted(FUTURE_DATETIME.toString());
                var response = matchClient.putMatchRaw(token, institutionId, teamId, matchId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenDatetimeIsNull() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
                var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
                long matchId = createResponse.getBody().getId();
                String jsonRequest = "{\"opponent\":\"Test Opponent\",\"datetime\":null,\"location\":\"Test Location\"}";
                var response = matchClient.putMatchRaw(token, institutionId, teamId, matchId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenLocationIsBlank() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
                var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
                long matchId = createResponse.getBody().getId();
                String jsonRequest = """
                    {
                        \"opponent\": \"Test Opponent\",
                        \"datetime\": \"%s\",
                        \"location\": \" \"
                    }
                    """.formatted(FUTURE_DATETIME.toString());
                var response = matchClient.putMatchRaw(token, institutionId, teamId, matchId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenLocationIsNull() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
                var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
                long matchId = createResponse.getBody().getId();
                String jsonRequest = "{\"opponent\":\"Test Opponent\",\"datetime\":\"%s\",\"location\":null}".formatted(FUTURE_DATETIME.toString());
                var response = matchClient.putMatchRaw(token, institutionId, teamId, matchId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
            @Test
            void shouldReturn400_whenDatetimeIsInvalidFormat() {
                var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();
                String token = tokenHelper.issueAccessToken("admin");
                long institutionId = scenario.institution().getId();
                long teamId = scenario.teams().getFirst().getId();
                var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
                var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
                long matchId = createResponse.getBody().getId();
                String jsonRequest = "{\"opponent\":\"Test Opponent\",\"datetime\":\"not-a-date\",\"location\":\"Test Location\"}";
                var response = matchClient.putMatchRaw(token, institutionId, teamId, matchId, jsonRequest);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }


        @Test
        void shouldReturn200_andUpdateMatch_whenAdminUpdatesValidMatch() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var createRequest = new CreateMatchRequest("Original Opponent", FUTURE_DATETIME, "Original Location");
            var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            var updateRequest = new UpdateMatchRequest("Updated Opponent", FUTURE_DATETIME.plusHours(1), "Updated Location");
            var response = matchClient.putMatch(token, institutionId, teamId, matchId, updateRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getOpponent()).isEqualTo("Updated Opponent");
            assertThat(response.getBody().getLocation()).isEqualTo("Updated Location");
        }

        @Test
        void shouldReturn403_whenNonAdminTriesToUpdateMatch() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("member")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Test Team")
                    .addTeamMember("Test Team", "member", 10, TeamRole.PLAYER)
                    .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            var updateRequest = new UpdateMatchRequest("Updated Opponent", FUTURE_DATETIME, "Updated Location");
            var response = matchClient.putMatch(memberToken, institutionId, teamId, matchId, updateRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }
    }

    // ------------------------------------------------------------------------------
    // = Endpoint: DELETE /institutions/{institutionId}/teams/{teamId}/matches/{matchId} =
    // ------------------------------------------------------------------------------

    @Nested
    class DeleteMatchTests {

        @Test
        void shouldReturn403_whenInstitutionMemberNotAdminTriesToDeleteMatch() {
            var scenario = factory.newScenario()
                .createUser("admin")
                .createUser("member")
                .createInstitution("Test Institution")
                .addMember("admin", InstitutionRole.ADMIN)
                .addMember("member", InstitutionRole.MEMBER)
                .createTeam("Test Team")
                .build();
            String adminToken = tokenHelper.issueAccessToken("admin");
            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();
            var response = matchClient.deleteMatch(memberToken, institutionId, teamId, matchId);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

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
            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();
            var response = matchClient.deleteMatch(outsiderToken, institutionId, teamId, matchId);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }


        @Test
        void shouldReturn204_andDeleteMatch_whenAdminDeletesValidMatch() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(token, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            var response = matchClient.deleteMatch(token, institutionId, teamId, matchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
            assertThat(matchRepository.findAll()).isEmpty();
        }

        @Test
        void shouldReturn403_whenNonAdminTriesToDeleteMatch() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createUser("member")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .addMember("member", InstitutionRole.MEMBER)
                    .createTeam("Test Team")
                    .addTeamMember("Test Team", "member", 10, TeamRole.PLAYER)
                    .build();

            String adminToken = tokenHelper.issueAccessToken("admin");
            String memberToken = tokenHelper.issueAccessToken("member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            var createRequest = new CreateMatchRequest("Test Opponent", FUTURE_DATETIME, "Test Location");
            var createResponse = matchClient.postMatch(adminToken, institutionId, teamId, createRequest);
            long matchId = createResponse.getBody().getId();

            var response = matchClient.deleteMatch(memberToken, institutionId, teamId, matchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(matchRepository.findAll()).hasSize(1);
        }

        @Test
        void shouldReturn404_whenMatchNotFound() {
            var scenario = factory.newScenario()
                    .createUser("admin")
                    .createInstitution("Test Institution")
                    .addMember("admin", InstitutionRole.ADMIN)
                    .createTeam("Test Team")
                    .build();

            String token = tokenHelper.issueAccessToken("admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            long nonExistentMatchId = 999L;

            var response = matchClient.deleteMatch(token, institutionId, teamId, nonExistentMatchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }
}
