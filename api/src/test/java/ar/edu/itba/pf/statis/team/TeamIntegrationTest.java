package ar.edu.itba.pf.statis.team;

import static org.assertj.core.api.Assertions.*;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.team.dto.*;
import ar.edu.itba.pf.statis.team.membership.*;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.util.MockOAuth2ServerInitializer;
import ar.edu.itba.pf.statis.util.TestScenarioFactory;

import no.nav.security.mock.oauth2.MockOAuth2Server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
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

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = {MockOAuth2ServerInitializer.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TeamIntegrationTest {

    @Container @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @Autowired MockOAuth2Server mockOAuth2Server;

    @Autowired TestRestTemplate restTemplate;

    @Autowired TestScenarioFactory factory;

    @Autowired TeamRepository teamRepository;
    @Autowired TeamMemberRepository teamMemberRepository;

    private String issueToken(String sub) {
        return mockOAuth2Server.issueToken("default", sub).serialize();
    }

    @BeforeEach
    void clearDatabase() {
        factory.reset();
    }

    // -----------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/teams =
    // -----------------------------------------------------

    @Nested
    class GetTeamsByInstitutionTests {

        public record SliceResponse<T>(
                List<T> content,
                boolean last,
                boolean first,
                int numberOfElements,
                int size,
                int number,
                boolean empty) {}

        private ResponseEntity<SliceResponse<TeamDto>> getTeams(
                String token, long institutionId, String queryParams) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            String url = "/institutions/" + institutionId + "/teams" + queryParams;

            return restTemplate.exchange(
                    url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {});
        }

        @Test
        void shouldReturn200_andListTeams_whenUserIsMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("River Plate Handball")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .createTeam("Primera Masculina")
                            .createTeam("Primera Femenina")
                            .build();

            String token = issueToken("sub-member");
            long institutionId = scenario.institution().getId();

            var response = getTeams(token, institutionId, "");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).hasSize(2);
            assertThat(response.getBody().content())
                    .extracting(TeamDto::getName)
                    .containsExactlyInAnyOrder("Primera Masculina", "Primera Femenina");
        }

        @Test
        void shouldReturn200_andFilterByUserId() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub1") // filtrar por este
                            .createUser("sub2")
                            .createInstitution("SAG Ballester")
                            .addMember("sub1", InstitutionRole.MEMBER)
                            .addMember("sub2", InstitutionRole.MEMBER)
                            .createTeam("Juveniles")
                            .addTeamMember("Juveniles", "sub1", 4, TeamRole.GOALKEEPER)
                            .addTeamMember("Juveniles", "sub2", 11, TeamRole.PLAYER)
                            .build();

            String token = issueToken("sub1");
            long institutionId = scenario.institution().getId();
            long userId = scenario.getUser("sub1").getId();

            var response = getTeams(token, institutionId, "?userId=" + userId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().content()).hasSize(1);
            assertThat(response.getBody().content().getFirst().getName()).isEqualTo("Juveniles");
        }

        @Test
        void shouldReturn400_whenQueryParamInvalid() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("UNLu Handball")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .createTeam("Intermedia")
                            .build();

            String token = issueToken("sub-member");
            long institutionId = scenario.institution().getId();

            var response = getTeams(token, institutionId, "?userId=-10");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = issueToken("sub-ghost");

            var response = getTeams(token, 1, "");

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
                            .createTeam("Cadetes")
                            .build();

            String token = issueToken("sub-out");

            var response = getTeams(token, scenario.institution().getId(), "");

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
                                .addMember("sub-page", InstitutionRole.MEMBER)
                                .createTeam("Primera")
                                .createTeam("Reserva")
                                .createTeam("Tercera")
                                .build();

                String token = issueToken("sub-page");
                long institutionId = scenario.institution().getId();

                var response = getTeams(token, institutionId, "?size=2&page=0");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).hasSize(2);
                assertThat(slice.first()).isTrue();
                assertThat(slice.last()).isFalse(); // because there’s more than 2 total
                assertThat(slice.empty()).isFalse();
            }

            @Test
            void shouldReturnLastPage_whenPageableHitsEnd() {
                var scenario =
                        factory.newScenario()
                                .createUser("sub-page-last")
                                .createInstitution("Racing Club")
                                .addMember("sub-page-last", InstitutionRole.ADMIN)
                                .createTeam("A")
                                .createTeam("B")
                                .createTeam("C")
                                .build();

                String token = issueToken("sub-page-last");
                long institutionId = scenario.institution().getId();

                var response = getTeams(token, institutionId, "?size=2&page=1");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).hasSize(1);
                assertThat(slice.first()).isFalse();
                assertThat(slice.last()).isTrue();
            }

            @Test
            void shouldReturnEmptySlice_whenPageBeyondData() {
                var scenario =
                        factory.newScenario()
                                .createUser("sub-empty")
                                .createInstitution("Estudiantes")
                                .addMember("sub-empty", InstitutionRole.ADMIN)
                                .createTeam("OnlyTeam")
                                .build();

                String token = issueToken("sub-empty");
                long institutionId = scenario.institution().getId();

                var response = getTeams(token, institutionId, "?size=2&page=5");

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                var slice = response.getBody();
                assertThat(slice).isNotNull();
                assertThat(slice.content()).isEmpty();
                assertThat(slice.empty()).isTrue();
            }
        }
    }

    // -----------------------------------------------------
    // = Endpoint: POST /institutions/{institutionId}/teams =
    // -----------------------------------------------------

    @Nested
    class PostTeamTests {

        private ResponseEntity<TeamDto> postTeam(
                String token, long institutionId, CreateTeamRequest body) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.postForEntity(
                    "/institutions/" + institutionId + "/teams",
                    new HttpEntity<>(body, headers),
                    TeamDto.class);
        }

        private ResponseEntity<String> postTeamRaw(String token, long institutionId, String json) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.postForEntity(
                    "/institutions/" + institutionId + "/teams",
                    new HttpEntity<>(json, headers),
                    String.class);
        }

        @Test
        void shouldReturn201_andPersistTeam_whenAdminCreatesValidTeam() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Atlanta")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-admin");
            long institutionId = scenario.institution().getId();
            var request = new CreateTeamRequest("Inferiores");

            var response = postTeam(token, institutionId, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getName()).isEqualTo("Inferiores");

            assertThat(teamRepository.findAll()).hasSize(1);
            var team = teamRepository.findAll().get(0);

            assertThat(team.getName()).isEqualTo("Inferiores");
            assertThat(team.getInstitution().getId()).isEqualTo(institutionId);
        }

        @Test
        void shouldReturn403_whenNonAdminTriesToCreateTeam() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Quilmes")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .build();

            String token = issueToken("sub-member");
            var request = new CreateTeamRequest("Reserva");

            var response = postTeam(token, scenario.institution().getId(), request);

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
                            .build();

            String token = issueToken("sub-stranger");
            var request = new CreateTeamRequest("Primera");

            var response = postTeam(token, scenario.institution().getId(), request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = issueToken("sub-ghost");
            var request = new CreateTeamRequest("Fantasma");

            var response = postTeam(token, 1, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn409_whenTeamNameAlreadyExists() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Platense")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Juveniles")
                            .build();

            String token = issueToken("sub-admin");
            var request = new CreateTeamRequest("Juveniles");

            var response = postTeam(token, scenario.institution().getId(), request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Nested
        class Validation {

            String token;
            long institutionId;

            @BeforeEach
            void setup() {
                var scenario =
                        factory.newScenario()
                                .createUser("sub-validate")
                                .createInstitution("Morón")
                                .addMember("sub-validate", InstitutionRole.ADMIN)
                                .build();

                token = issueToken("sub-validate");
                institutionId = scenario.institution().getId();
            }

            @Test
            void shouldReturn400_whenTeamNameIsBlank() {
                var request = new CreateTeamRequest(" ");
                var response = postTeam(token, institutionId, request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenTeamNameTooLong() {
                String name = "a".repeat(101);
                var request = new CreateTeamRequest(name);

                var response = postTeam(token, institutionId, request);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenTeamNameIsNull() {
                String json = "{\"name\":null}";
                var response = postTeamRaw(token, institutionId, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -----------------------------------------------------
    // = Endpoint: GET /institutions/{institutionId}/teams/{id} =
    // -----------------------------------------------------

    @Nested
    class GetTeamByIdTests {

        private ResponseEntity<TeamDto> getTeam(String token, long institutionId, long teamId) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            String url = "/institutions/" + institutionId + "/teams/" + teamId;
            return restTemplate.exchange(url, HttpMethod.GET, entity, TeamDto.class);
        }

        @Test
        void shouldReturn200_andTeamDetails_whenUserIsMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-ok")
                            .createInstitution("Talleres")
                            .addMember("sub-ok", InstitutionRole.MEMBER)
                            .createTeam("Futsal")
                            .build();

            String token = issueToken("sub-ok");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().get(0).getId();

            var response = getTeam(token, institutionId, teamId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getId()).isEqualTo(teamId);
            assertThat(response.getBody().getName()).isEqualTo("Futsal");
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-missing")
                            .createInstitution("Ferro")
                            .addMember("sub-missing", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-missing");
            long institutionId = scenario.institution().getId();

            var response = getTeam(token, institutionId, 999999L); // non-existent team

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");
            String token = issueToken("sub-ghost");

            var response = getTeam(token, 1, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenUserNotMemberOfInstitution() {

            var scenario =
                    factory.newScenario()
                            .createUser("sub-out")
                            .createUser("sub-in")
                            .createInstitution("Defensores")
                            .addMember("sub-in", InstitutionRole.ADMIN)
                            .createTeam("Juveniles")
                            .build();

            String token = issueToken("sub-out");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().get(0).getId();

            var response = getTeam(token, institutionId, teamId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamExistsButInOtherInstitution() {
            var scenarioWithTeam =
                    factory.newScenario()
                            .createUser("sub-in1")
                            .createInstitution("Huracán")
                            .addMember("sub-in1", InstitutionRole.ADMIN)
                            .createTeam("Reserva")
                            .build();

            var institutionWithoutTeam =
                    factory.newScenario()
                            .createUser("sub-in2")
                            .createInstitution("Banfield")
                            .addMember("sub-in2", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-in2");

            var response =
                    getTeam(
                            token,
                            institutionWithoutTeam.institution().getId(),
                            scenarioWithTeam.teams().get(0).getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // -----------------------------------------------------
    // = Endpoint: PUT /institutions/{institutionId}/teams/{id} =
    // -----------------------------------------------------

    @Nested
    class PutTeamTests {

        private ResponseEntity<TeamDto> putTeam(
                String token, long institutionId, long teamId, UpdateTeamRequest body) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.exchange(
                    "/institutions/" + institutionId + "/teams/" + teamId,
                    HttpMethod.PUT,
                    new HttpEntity<>(body, headers),
                    TeamDto.class);
        }

        private ResponseEntity<String> putTeamRaw(
                String token, long institutionId, long teamId, String json) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.exchange(
                    "/institutions/" + institutionId + "/teams/" + teamId,
                    HttpMethod.PUT,
                    new HttpEntity<>(json, headers),
                    String.class);
        }

        @Test
        void shouldReturn200_andUpdateTeam_whenAdminAndValidRequest() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Chacarita")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .build();

            String token = issueToken("sub-admin");
            long instId = scenario.institution().getId();
            long teamId = scenario.teams().get(0).getId();

            var req = new UpdateTeamRequest("Juveniles");

            var response = putTeam(token, instId, teamId, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getName()).isEqualTo("Juveniles");
            assertThat(response.getBody().getId()).isEqualTo(teamId);

            var team = teamRepository.findById(teamId);
            assertThat(team).isPresent();
            assertThat(team.get().getName()).isEqualTo("Juveniles");
        }

        @Test
        void shouldReturn403_whenUserIsNotAdmin() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-nonadmin")
                            .createInstitution("All Boys")
                            .addMember("sub-nonadmin", InstitutionRole.MEMBER)
                            .createTeam("Reserva")
                            .build();

            String token = issueToken("sub-nonadmin");
            var req = new UpdateTeamRequest("Juveniles");

            var response =
                    putTeam(
                            token,
                            scenario.institution().getId(),
                            scenario.teams().get(0).getId(),
                            req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenUserIsNotMember() {

            var scenario =
                    factory.newScenario()
                            .createUser("sub-out")
                            .createUser("sub-in")
                            .createInstitution("Arsenal")
                            .addMember("sub-in", InstitutionRole.ADMIN)
                            .createTeam("Juveniles")
                            .build();

            String token = issueToken("sub-out");

            var req = new UpdateTeamRequest("Reserva");

            var response =
                    putTeam(
                            token,
                            scenario.institution().getId(),
                            scenario.teams().get(0).getId(),
                            req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-ghost")
                            .createInstitution("Chicago")
                            .addMember("sub-ghost", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-ghost");
            long institutionId = scenario.institution().getId();

            var req = new UpdateTeamRequest("Reserva");

            var response = putTeam(token, institutionId, 999999L, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-ghost");

            String token = issueToken("sub-ghost");
            var req = new UpdateTeamRequest("Reserva");

            var response = putTeam(token, 1, 1, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn409_whenNameAlreadyExists() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-dup")
                            .createInstitution("Lanús")
                            .addMember("sub-dup", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .createTeam("Reserva")
                            .build();

            String token = issueToken("sub-dup");
            long institutionId = scenario.institution().getId();
            long teamIdToUpdate = scenario.teams().get(0).getId(); // "Primera"

            var req = new UpdateTeamRequest("Reserva"); // duplicate

            var response = putTeam(token, institutionId, teamIdToUpdate, req);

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
                                .createUser("sub-val")
                                .createInstitution("Almagro")
                                .addMember("sub-val", InstitutionRole.ADMIN)
                                .createTeam("Original")
                                .build();

                token = issueToken("sub-val");
                institutionId = scenario.institution().getId();
                teamId = scenario.teams().get(0).getId();
            }

            @Test
            void shouldReturn400_whenNameIsBlank() {
                var req = new UpdateTeamRequest(" ");
                var response = putTeam(token, institutionId, teamId, req);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenNameTooLong() {
                String longName = "a".repeat(101);
                var req = new UpdateTeamRequest(longName);
                var response = putTeam(token, institutionId, teamId, req);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReturn400_whenNameIsNull() {
                String json = "{\"name\":null}";
                var response = putTeamRaw(token, institutionId, teamId, json);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -----------------------------------------------------
    // = Endpoint: DELETE /institutions/{institutionId}/teams/{id} =
    // -----------------------------------------------------

    @Nested
    class DeleteTeamTests {

        private ResponseEntity<Void> deleteTeam(String token, long institutionId, long teamId) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            String url = "/institutions/" + institutionId + "/teams/" + teamId;
            return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
        }

        @Test
        void shouldReturn204_andDeleteTeam_whenAdmin() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("San Martín")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .createTeam("Primera")
                            .build();

            String token = issueToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().get(0).getId();

            var response = deleteTeam(token, institutionId, teamId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
            assertThat(teamRepository.findById(teamId)).isEmpty();
        }

        @Test
        void shouldDeleteTeamAndMembers_whenAdminDeletesTeam() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createUser("sub-player")
                            .createInstitution("Gimnasia")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .addMember("sub-player", InstitutionRole.MEMBER)
                            .createTeam("Inferiores")
                            .addTeamMember("Inferiores", "sub-player", 10, TeamRole.PLAYER)
                            .build();

            String token = issueToken("sub-admin");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().get(0).getId();

            assertThat(teamMemberRepository.findAll()).hasSize(1);

            var response = deleteTeam(token, institutionId, teamId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
            assertThat(teamRepository.findById(teamId)).isEmpty();
            assertThat(teamMemberRepository.findAll()).isEmpty();
        }

        @Test
        void shouldReturn403_whenUserIsNotAdmin() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Temperley")
                            .addMember("sub-member", InstitutionRole.MEMBER)
                            .createTeam("Reserva")
                            .build();

            String token = issueToken("sub-member");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().get(0).getId();

            var response = deleteTeam(token, institutionId, teamId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(teamRepository.findById(teamId)).isPresent();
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

            String token = issueToken("sub-out");
            long institutionId = scenario.institution().getId();
            long teamId = scenario.teams().get(0).getId();

            var response = deleteTeam(token, institutionId, teamId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(teamRepository.findById(teamId)).isPresent();
        }

        @Test
        void shouldReturn404_whenTeamDoesNotExist() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-ghost")
                            .createInstitution("Tigre")
                            .addMember("sub-ghost", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-ghost");
            long institutionId = scenario.institution().getId();

            var response = deleteTeam(token, institutionId, 999999L);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }
}
