package ar.edu.itba.pf.statis.training.absence;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.itba.pf.statis.training.TrainingRepository;
import ar.edu.itba.pf.statis.training.TrainingTemplateRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;
import ar.edu.itba.pf.statis.training.absence.dto.CreateTrainingAbsenceRequest;
import ar.edu.itba.pf.statis.team.membership.TeamMemberTestClient;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

class TrainingAbsenceIntegrationTest extends IntegrationTestBase {

    @Autowired
    TrainingAbsenceTestClient trainingAbsenceClient;

    @Autowired
    TrainingAbsenceRepository trainingAbsenceRepository;

    @Autowired
    TrainingTemplateRepository trainingTemplateRepository;

    @Autowired
    TrainingRepository trainingRepository;

    @Autowired
    TeamMemberTestClient teamMemberClient;

    // -----------------------------------------------------
    // = Endpoint: POST /institutions/{institutionId}/trainings/{trainingId}/absences =
    // -----------------------------------------------------

    @Nested
    class PostTrainingAbsenceTests {

        @Test
        void shouldReturn201_andPersistTrainingAbsence_whenValidRequest() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player")
                            .createInstitution("River Plate Handball")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player", 10, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Create training absence
            String playerToken = tokenHelper.issueAccessToken("sub-player");
            var request = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player").getId(), "Sick");

            var response = trainingAbsenceClient.postTrainingAbsence(playerToken, institutionId, trainingId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getUserId()).isEqualTo(scenario.getUser("sub-player").getId());
            assertThat(response.getBody().getTrainingId()).isEqualTo(trainingId);
            assertThat(response.getBody().getReason()).isEqualTo("Sick");
            assertThat(response.getBody().getUrl()).isNotNull();

            // Verify absence is persisted in repository
            assertThat(trainingAbsenceRepository.findAll()).hasSize(1);
            var absence = trainingAbsenceRepository.findAll().getFirst();
            assertThat(absence.getId().getUserId()).isEqualTo(scenario.getUser("sub-player").getId());
            assertThat(absence.getId().getTrainingId()).isEqualTo(trainingId);
            assertThat(absence.getReason()).isEqualTo("Sick");
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = tokenHelper.issueAccessToken("sub-ghost");
            var request = new CreateTrainingAbsenceRequest(1L, "Sick");

            var response = trainingAbsenceClient.postTrainingAbsenceRaw(token, 1, 1, 
                    "{\"userId\":1,\"reason\":\"Sick\"}");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTrainingDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Test Institution")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            var request = new CreateTrainingAbsenceRequest(1L, "Sick");

            var response = trainingAbsenceClient.postTrainingAbsenceRaw(token, scenario.institution().getId(), 999999L,
                    "{\"userId\":1,\"reason\":\"Sick\"}");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserIsNotMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createUser("sub-admin")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            var request = new CreateTrainingAbsenceRequest(1L, "Sick");

            var response = trainingAbsenceClient.postTrainingAbsenceRaw(token, scenario.institution().getId(), 1,
                    "{\"userId\":1,\"reason\":\"Sick\"}");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserIsNotTeamMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-member")
                            .createUser("sub-player")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .addMember("sub-player", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player", 10, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Try to create absence for non-team member
            String memberToken = tokenHelper.issueAccessToken("sub-member");
            var request = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player").getId(), "Sick");

            var response = trainingAbsenceClient.postTrainingAbsenceRaw(memberToken, institutionId, trainingId,
                    "{\"userId\":" + scenario.getUser("sub-member").getId() + ",\"reason\":\"Sick\"}");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn403_whenRequesterIsNotTheUser() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player1")
                            .createUser("sub-player2")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player1", InstitutionRole.MEMBER)
                            .addMember("sub-player2", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player1", 10, TeamRole.PLAYER)
                            .addTeamMember("Primera", "sub-player2", 11, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Try to create absence for different user
            String player1Token = tokenHelper.issueAccessToken("sub-player1");
            var request = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player2").getId(), "Sick");

            var response = trainingAbsenceClient.postTrainingAbsenceRaw(player1Token, institutionId, trainingId,
                    "{\"userId\":" + scenario.getUser("sub-player2").getId() + ",\"reason\":\"Sick\"}");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn409_whenAbsenceAlreadyExists() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player", 10, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Create first absence
            String playerToken = tokenHelper.issueAccessToken("sub-player");
            var request = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player").getId(), "Sick");
            trainingAbsenceClient.postTrainingAbsence(playerToken, institutionId, trainingId, request);

            // Try to create duplicate absence
            var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                    "{\"userId\":" + scenario.getUser("sub-player").getId() + ",\"reason\":\"Sick\"}");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Nested
        class Validation {

            String adminToken;
            String playerToken;
            long institutionId;
            long trainingId;
            long userId;

            @BeforeEach
            void setup() {
                var scenario =
                        factory.newScenario()
                                .createUser("sub-admin")
                                .createUser("sub-player")
                                .createInstitution("Test Institution")
                                .addMember("sub-admin", InstitutionRole.ADMIN)
                                .addMember("sub-player", InstitutionRole.MEMBER)
                                .createTeam("Primera")
                                .addTeamMember("Primera", "sub-player", 10, TeamRole.PLAYER)
                                .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                                .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                                .build();

                adminToken = tokenHelper.issueAccessToken("sub-admin");
                playerToken = tokenHelper.issueAccessToken("sub-player");
                institutionId = scenario.institution().getId();
                userId = scenario.getUser("sub-player").getId();
                trainingId = scenario.trainings().getFirst().getId();
            }

            @Test
            void shouldReturn400_whenUserIdIsNegative() {
                var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                        "{\"userId\":-1,\"reason\":\"Sick\"}");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenUserIdIsZero() {
                var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                        "{\"userId\":0,\"reason\":\"Sick\"}");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenReasonIsBlank() {
                var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                        "{\"userId\":" + userId + ",\"reason\":\"   \"}");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenReasonIsEmpty() {
                var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                        "{\"userId\":" + userId + ",\"reason\":\"\"}");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenReasonIsTooLong() {
                String longReason = "a".repeat(1001);
                var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                        "{\"userId\":" + userId + ",\"reason\":\"" + longReason + "\"}");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenUserIdIsNull() {
                var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                        "{\"reason\":\"Sick\"}");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenReasonIsNull() {
                var response = trainingAbsenceClient.postTrainingAbsenceRaw(playerToken, institutionId, trainingId,
                        "{\"userId\":" + userId + "}");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -----------------------------------------------------
    // = Endpoint: DELETE /institutions/{institutionId}/trainings/{trainingId}/absences/{userId} =
    // -----------------------------------------------------

    @Nested
    class DeleteTrainingAbsenceTests {

        @Test
        void shouldReturn204_andDeleteTrainingAbsence_whenUserDeletesOwnAbsence() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player", 10, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Create training absence
            String playerToken = tokenHelper.issueAccessToken("sub-player");
            var request = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player").getId(), "Sick");
            trainingAbsenceClient.postTrainingAbsence(playerToken, institutionId, trainingId, request);

            // Verify absence exists
            assertThat(trainingAbsenceRepository.findAll()).hasSize(1);

            // Delete absence
            var response = trainingAbsenceClient.deleteTrainingAbsence(
                    playerToken, institutionId, trainingId, scenario.getUser("sub-player").getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

            // Verify absence is deleted
            assertThat(trainingAbsenceRepository.findAll()).isEmpty();
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = tokenHelper.issueAccessToken("sub-ghost");

            var response = trainingAbsenceClient.deleteTrainingAbsence(token, 1, 1, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTrainingDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Test Institution")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");

            var response = trainingAbsenceClient.deleteTrainingAbsence(token, scenario.institution().getId(), 999999L, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn403_whenUserIsNotTheUser() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player1")
                            .createUser("sub-player2")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player1", InstitutionRole.MEMBER)
                            .addMember("sub-player2", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player1", 10, TeamRole.PLAYER)
                            .addTeamMember("Primera", "sub-player2", 11, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Create absence for player1
            String player1Token = tokenHelper.issueAccessToken("sub-player1");
            var request = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player1").getId(), "Sick");
            trainingAbsenceClient.postTrainingAbsence(player1Token, institutionId, trainingId, request);

            // Try to delete player1's absence as player2
            String player2Token = tokenHelper.issueAccessToken("sub-player2");
            var response = trainingAbsenceClient.deleteTrainingAbsence(
                    player2Token, institutionId, trainingId, scenario.getUser("sub-player1").getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

            // Verify absence still exists
            assertThat(trainingAbsenceRepository.findAll()).hasSize(1);
        }
    }

    // -----------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/trainings/{trainingId}/absences =
    // -----------------------------------------------------

    @Nested
    class GetTrainingAbsencesTests {

        @Test
        void shouldReturn200_andEmptyList_whenNoAbsencesExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-member")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Get absences
            String memberToken = tokenHelper.issueAccessToken("sub-member");
            var response = trainingAbsenceClient.getTrainingAbsences(memberToken, institutionId, trainingId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).isEmpty();
        }

        @Test
        void shouldReturn200_andListAbsences_whenAbsencesExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player1")
                            .createUser("sub-player2")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player1", InstitutionRole.MEMBER)
                            .addMember("sub-player2", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player1", 10, TeamRole.PLAYER)
                            .addTeamMember("Primera", "sub-player2", 11, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();

            // Create absences
            String player1Token = tokenHelper.issueAccessToken("sub-player1");
            String player2Token = tokenHelper.issueAccessToken("sub-player2");
            var request1 = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player1").getId(), "Sick");
            var request2 = new CreateTrainingAbsenceRequest(
                    scenario.getUser("sub-player2").getId(), "Injured");
            trainingAbsenceClient.postTrainingAbsence(player1Token, institutionId, trainingId, request1);
            trainingAbsenceClient.postTrainingAbsence(player2Token, institutionId, trainingId, request2);

            // Get absences
            String memberToken = tokenHelper.issueAccessToken("sub-player1");
            var response = trainingAbsenceClient.getTrainingAbsences(memberToken, institutionId, trainingId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).hasSize(2);
            assertThat(response.getBody())
                    .extracting("userId")
                    .containsExactlyInAnyOrder(
                            scenario.getUser("sub-player1").getId(),
                            scenario.getUser("sub-player2").getId());
            assertThat(response.getBody())
                    .extracting("reason")
                    .containsExactlyInAnyOrder("Sick", "Injured");
            assertThat(response.getBody())
                    .allMatch(absence -> absence.getTrainingId().equals(trainingId));
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = tokenHelper.issueAccessToken("sub-ghost");

            var response = trainingAbsenceClient.getTrainingAbsencesRaw(token, 1, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTrainingDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Test Institution")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");

            var response = trainingAbsenceClient.getTrainingAbsencesRaw(token, scenario.institution().getId(), 999999L);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserIsNotMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createUser("sub-admin")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");

            var response = trainingAbsenceClient.getTrainingAbsencesRaw(token, scenario.institution().getId(), 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // -----------------------------------------------------
    // = Event: UserRemovedFromTeamEvent =
    // -----------------------------------------------------

    @Nested
    class UserRemovedFromTeamEventTests {

        @Test
        void shouldDeleteTrainingAbsence_whenUserIsRemovedFromTeam() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .addTeamMember("Primera", "sub-player", 10, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();
            long teamId = scenario.teams().getFirst().getId();
            long userId = scenario.getUser("sub-player").getId();

            // Create training absence
            String playerToken = tokenHelper.issueAccessToken("sub-player");
            var request = new CreateTrainingAbsenceRequest(userId, "Sick");
            trainingAbsenceClient.postTrainingAbsence(playerToken, institutionId, trainingId, request);

            // Verify absence exists
            assertThat(trainingAbsenceRepository.findAll()).hasSize(1);

            // Remove user from team
            String adminToken = tokenHelper.issueAccessToken("sub-admin");
            teamMemberClient.delete(adminToken, institutionId, teamId, userId);

            // Verify absence is deleted
            assertThat(trainingAbsenceRepository.findAll()).isEmpty();
        }

        @Test
        void shouldPreserveTrainingAbsence_whenUserIsRemovedFromOneTeamButRemainsInAnotherForSameTraining() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player1")
                            .createUser("sub-player2")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player1", InstitutionRole.MEMBER)
                            .addMember("sub-player2", InstitutionRole.MEMBER)
                            .createTeam("Primera")
                            .createTeam("Reserva")
                            .addTeamMember("Primera", "sub-player1", 10, TeamRole.PLAYER)
                            .addTeamMember("Reserva", "sub-player1", 11, TeamRole.PLAYER)
                            .addTeamMember("Primera", "sub-player2", 12, TeamRole.PLAYER)
                            .createTrainingTemplate(DayOfWeek.MONDAY, LocalTime.of(10, 0), "Primera", "Reserva")
                            .createTraining("MONDAY", LocalTime.of(10, 0), LocalDate.of(2024, 1, 15))
                            .build();

            long institutionId = scenario.institution().getId();
            long trainingId = scenario.trainings().getFirst().getId();
            long primeraTeamId = scenario.teams().get(0).getId();
            long reservaTeamId = scenario.teams().get(1).getId();
            long player1Id = scenario.getUser("sub-player1").getId();
            long player2Id = scenario.getUser("sub-player2").getId();

            // Create training absences for both players
            String player1Token = tokenHelper.issueAccessToken("sub-player1");
            String player2Token = tokenHelper.issueAccessToken("sub-player2");
            var request1 = new CreateTrainingAbsenceRequest(player1Id, "Sick");
            var request2 = new CreateTrainingAbsenceRequest(player2Id, "Injured");
            trainingAbsenceClient.postTrainingAbsence(player1Token, institutionId, trainingId, request1);
            trainingAbsenceClient.postTrainingAbsence(player2Token, institutionId, trainingId, request2);

            // Verify both absences exist
            assertThat(trainingAbsenceRepository.findAll()).hasSize(2);

            // Remove player1 from Primera team (but still in Reserva team for same training)
            String adminToken = tokenHelper.issueAccessToken("sub-admin");
            teamMemberClient.delete(adminToken, institutionId, primeraTeamId, player1Id);

            // Verify player1's absence is preserved (still in Reserva team)
            // Verify player2's absence is preserved (still in Primera team)
            assertThat(trainingAbsenceRepository.findAll()).hasSize(2);
            assertThat(trainingAbsenceRepository.findAll())
                    .extracting("id.userId")
                    .containsExactlyInAnyOrder(player1Id, player2Id);

            // Now remove player1 from Reserva team (last team for this training)
            teamMemberClient.delete(adminToken, institutionId, reservaTeamId, player1Id);

            // Verify player1's absence is now deleted (removed from all teams for this training)
            // Verify player2's absence is still preserved
            assertThat(trainingAbsenceRepository.findAll()).hasSize(1);
            assertThat(trainingAbsenceRepository.findAll().getFirst().getId().getUserId()).isEqualTo(player2Id);
        }
    }
}