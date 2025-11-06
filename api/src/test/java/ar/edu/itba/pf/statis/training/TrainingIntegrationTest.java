package ar.edu.itba.pf.statis.training;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.testsupport.IntegrationTestBase;
import ar.edu.itba.pf.statis.training.dto.CreateTrainingTemplateRequest;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

class TrainingIntegrationTest extends IntegrationTestBase {

    @Autowired
    TrainingTestClient trainingClient;

    @Autowired
    TrainingTemplateRepository trainingTemplateRepository;
    @Autowired
    TrainingRepository trainingRepository;

    // Note: Lazy loading issues are resolved by:
    // 1. Using @EntityGraph annotations in repository methods to eagerly fetch relationships
    // 2. Using available IDs directly instead of traversing relationships when possible
    // This approach maintains performance while avoiding LazyInitializationException in tests

    // -----------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/trainings =
    // -----------------------------------------------------

    @Nested
    class GetTrainingsTests {

        @Test
        void shouldReturn200_andEmptySlice_whenNoTrainingsExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("River Plate Handball")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();

            var response = trainingClient.getTrainings(token, institutionId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).isEmpty();
        }

        @Test
        void shouldReturn200_andFilterByTeam() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub1")
                            .createUser("sub2")
                            .createInstitution("SAG Ballester")
                            .addMember("sub1", InstitutionRole.ADMIN)
                            .addMember("sub2", InstitutionRole.MEMBER)
                            .createTeam("Juveniles")
                            .createTeam("Seniors")
                            .addTeamMember("Juveniles", "sub1", 4, TeamRole.GOALKEEPER)
                            .addTeamMember("Seniors", "sub2", 11, TeamRole.PLAYER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub1");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().stream().filter((t) -> t.getName().equals("Juveniles")).findFirst().get().getId();

            var response = trainingClient.getTrainings(token, institutionId, "?teamIds=" + teamId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = tokenHelper.issueAccessToken("sub-ghost");

            var response = trainingClient.getTrainings(token, 1, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserIsNotMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-out")
                            .createUser("sub-in")
                            .createInstitution("Villa Modelo Handball")
                            .addMember("sub-in", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-out");

            var response = trainingClient.getTrainings(token, scenario.institution().getId(), "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamNotFound() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Test Institution")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();

            var response = trainingClient.getTrainings(token, institutionId, "?teamIds=999999");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Nested
        class Paging {

            @Test
            void shouldReturnFirstPage_whenPageableRequested() {
                var scenario =
                        factory.newScenario()
                                .createUser("sub-page")
                                .createInstitution("San Lorenzo")
                                .addMember("sub-page", InstitutionRole.ADMIN)
                                .build();

                String token = tokenHelper.issueAccessToken("sub-page");
                long institutionId = scenario.institution().getId();

                var response = trainingClient.getTrainings(token, institutionId, "?size=2&page=0");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).isEmpty();
                assertThat(slice.first()).isTrue();
                assertThat(slice.last()).isTrue();
                assertThat(slice.empty()).isTrue();
            }
        }
    }

    // -----------------------------------------------------
    // = Endpoint: POST /institutions/{institutionId}/training-templates =
    // -----------------------------------------------------

    @Nested
    class PostTrainingTemplateTests {

        @Test
        void shouldReturn200_andPersistTrainingTemplate_whenAdminCreatesValidTemplate() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Atlanta")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateTrainingTemplateRequest(
                    DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(teamId));

            // Verify initial state
            assertThat(trainingTemplateRepository.findAll()).isEmpty();
            assertThat(trainingRepository.findAll()).isEmpty();

            var response = trainingClient.postTrainingTemplate(token, institutionId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getDay()).isEqualTo(DayOfWeek.MONDAY);
            assertThat(response.getBody().getTime()).isEqualTo(LocalTime.of(10, 0));

            // Verify template is persisted in repository
            assertThat(trainingTemplateRepository.findAll()).hasSize(1);
            var template = trainingTemplateRepository.findAllWithTeams().getFirst();
            assertThat(template.getId()).isEqualTo(response.getBody().getId());
            assertThat(template.getDay()).isEqualTo(DayOfWeek.MONDAY);
            assertThat(template.getTime()).isEqualTo(LocalTime.of(10, 0));
            assertThat(template.getInstitution().getId()).isEqualTo(institutionId);
            assertThat(template.getTeams()).hasSize(1);
            assertThat(template.getTeams().stream().findFirst().get().getId()).isEqualTo(teamId);

            // Verify 3 trainings are created (one for each week)
            assertThat(trainingRepository.findAll()).hasSize(3);
            var trainings = trainingRepository.findAll();
            assertThat(trainings).allMatch(training -> 
                    training.getTrainingTemplate().getId().equals(template.getId()));
            assertThat(trainings).allMatch(training -> 
                    training.getDate().getDayOfWeek() == DayOfWeek.MONDAY);
            assertThat(trainings).allMatch(training -> 
                    training.getTrainingTemplate().getTime().equals(LocalTime.of(10, 0)));
        }

        @Test
        void shouldReturn403_whenNonAdminTriesToCreateTemplate() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Quilmes")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .createTeam("Reserva")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateTrainingTemplateRequest(
                    DayOfWeek.TUESDAY, LocalTime.of(15, 0), List.of(teamId));

            var response = trainingClient.postTrainingTemplate(token, institutionId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenUserNotMemberOfInstitution() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-stranger")
                            .createUser("sub-internal")
                            .createInstitution("Nueva Chicago")
                            .addMember("sub-internal", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-stranger");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateTrainingTemplateRequest(
                    DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), List.of(teamId));

            var response = trainingClient.postTrainingTemplate(token, institutionId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = tokenHelper.issueAccessToken("sub-ghost");
            var request = new CreateTrainingTemplateRequest(
                    DayOfWeek.THURSDAY, LocalTime.of(11, 0), List.of(1L));

            var response = trainingClient.postTrainingTemplate(token, 1, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamNotFound() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            var request = new CreateTrainingTemplateRequest(
                    DayOfWeek.FRIDAY, LocalTime.of(16, 0), List.of(999999L));

            var response = trainingClient.postTrainingTemplate(token, institutionId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn409_whenTemplateConflictsWithExisting() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Platense")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Juveniles")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();
            var request = new CreateTrainingTemplateRequest(
                    DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(teamId));

            // Create first template
            trainingClient.postTrainingTemplate(token, institutionId, request);

            // Try to create duplicate
            var response = trainingClient.postTrainingTemplate(token, institutionId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Nested
        class Validation {

            String token;
            long institutionId;
            long teamId;

            @BeforeEach
            void setup() {
                var scenario =
                        factory.newScenario()
                                .createUser("sub-validate")
                                .createInstitution("Morón")
                                .addMember("sub-validate", InstitutionRole.ADMIN)
                                .createTeam("Validation Team")
                                .build();

                token = tokenHelper.issueAccessToken("sub-validate");
                institutionId = scenario.institution().getId();
                teamId = scenario.teams().getFirst().getId();
            }

            @Test
            void shouldReturn400_whenTimeIsNull() {
                var request = new CreateTrainingTemplateRequest(DayOfWeek.MONDAY, null, List.of(teamId));
                var response = trainingClient.postTrainingTemplate(token, institutionId, request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenDayIsNull() {
                var request = new CreateTrainingTemplateRequest(null, LocalTime.of(10, 0), List.of(teamId));
                var response = trainingClient.postTrainingTemplate(token, institutionId, request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenTeamsListIsEmpty() {
                var request = new CreateTrainingTemplateRequest(DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of());
                var response = trainingClient.postTrainingTemplate(token, institutionId, request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenTeamsListIsNull() {
                var request = new CreateTrainingTemplateRequest(DayOfWeek.MONDAY, LocalTime.of(10, 0), null);
                var response = trainingClient.postTrainingTemplate(token, institutionId, request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -----------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/training-templates =
    // -----------------------------------------------------

    @Nested
    class GetTrainingTemplatesTests {

        @Test
        void shouldReturn200_andEmptyList_whenNoTemplatesExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("River Plate Handball")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();

            var response = trainingClient.getTrainingTemplates(token, institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).isEmpty();
        }

        @Test
        void shouldReturn200_andListTemplates_whenTemplatesExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Test Institution")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .createTeam("Reserva")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long teamId1 = scenario.teams().get(0).getId();
            long teamId2 = scenario.teams().get(1).getId();

            // Create templates
            var request1 = new CreateTrainingTemplateRequest(DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(teamId1));
            var request2 = new CreateTrainingTemplateRequest(DayOfWeek.WEDNESDAY, LocalTime.of(15, 0), List.of(teamId2));
            trainingClient.postTrainingTemplate(token, institutionId, request1);
            trainingClient.postTrainingTemplate(token, institutionId, request2);

            var response = trainingClient.getTrainingTemplates(token, institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody()).hasSize(2);
        }

        @Test
        void shouldReturn404_whenUserNotMemberOfInstitution() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-stranger")
                            .createUser("sub-internal")
                            .createInstitution("Nueva Chicago")
                            .addMember("sub-internal", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-stranger");

            var response = trainingClient.getTrainingTemplatesRaw(token, scenario.institution().getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = tokenHelper.issueAccessToken("sub-ghost");

            var response = trainingClient.getTrainingTemplatesRaw(token, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // -----------------------------------------------------
    // = Endpoint: DELETE /institutions/{institutionId}/training-templates/{templateId} =
    // -----------------------------------------------------

    @Nested
    class DeleteTrainingTemplateTests {

        @Test
        void shouldReturn204_andDeleteTemplate_whenAdmin() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("San Martín")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            // Create template
            var request = new CreateTrainingTemplateRequest(DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(teamId));
            var createResponse = trainingClient.postTrainingTemplate(token, institutionId, request);
            long templateId = createResponse.getBody().getId();

            // Verify template and trainings exist before deletion
            assertThat(trainingTemplateRepository.findAll()).hasSize(1);
            assertThat(trainingRepository.findAll()).hasSize(3);

            var response = trainingClient.deleteTrainingTemplate(token, institutionId, templateId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

            // Verify template is deleted from repository
            assertThat(trainingTemplateRepository.findById(templateId)).isEmpty();
            assertThat(trainingTemplateRepository.findAll()).isEmpty();

            // Verify associated trainings are also deleted
            assertThat(trainingRepository.findAll()).isEmpty();

            // Verify template is deleted via API
            var getResponse = trainingClient.getTrainingTemplates(token, institutionId);
            assertThat(getResponse.getBody()).isEmpty();
        }

        @Test
        void shouldReturn403_whenUserIsNotAdmin() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-member")
                            .createInstitution("Temperley")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .createTeam("Reserva")
                            .build();

            String adminToken = tokenHelper.issueAccessToken("sub-admin");
            String memberToken = tokenHelper.issueAccessToken("sub-member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            // Create template as admin first
            var request = new CreateTrainingTemplateRequest(DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(teamId));
            var createResponse = trainingClient.postTrainingTemplate(adminToken, institutionId, request);
            long templateId = createResponse.getBody().getId();

            // Verify template exists
            assertThat(trainingTemplateRepository.findById(templateId)).isPresent();

            // Try to delete template as non-admin member
            var response = trainingClient.deleteTrainingTemplate(memberToken, institutionId, templateId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

            // Verify template still exists after failed deletion attempt
            assertThat(trainingTemplateRepository.findById(templateId)).isPresent();
        }

        @Test
        void shouldReturn404_whenUserIsNotMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-out")
                            .createUser("sub-in")
                            .createInstitution("Central Córdoba")
                            .addMember("sub-in", InstitutionRole.ADMIN)
                            .createTeam("Juveniles")
                            .build();

            String token = tokenHelper.issueAccessToken("sub-out");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().getFirst().getId();

            // Create template first
            String adminToken = tokenHelper.issueAccessToken("sub-in");
            var request = new CreateTrainingTemplateRequest(DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(teamId));
            var createResponse = trainingClient.postTrainingTemplate(adminToken, institutionId, request);
            long templateId = createResponse.getBody().getId();

            var response = trainingClient.deleteTrainingTemplate(token, institutionId, templateId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTemplateDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-ghost")
                            .createInstitution("Tigre")
                            .addMember("sub-ghost", InstitutionRole.ADMIN)
                            .build();

            String token = tokenHelper.issueAccessToken("sub-ghost");
            long institutionId = scenario.institution().getId();

            var response = trainingClient.deleteTrainingTemplate(token, institutionId, 999999L);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = tokenHelper.issueAccessToken("sub-ghost");

            var response = trainingClient.deleteTrainingTemplate(token, 1, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }
}
