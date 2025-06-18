package ar.edu.itba.pf.statis.institution;

import static org.assertj.core.api.Assertions.*;

import ar.edu.itba.pf.statis.institution.dto.*;
import ar.edu.itba.pf.statis.institution.membership.*;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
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
@ContextConfiguration(initializers = {MockOAuth2ServerInitializer.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class InstitutionIntegrationTest {

    @Container @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");

    @Autowired MockOAuth2Server mockOAuth2Server;

    @Autowired TestRestTemplate restTemplate;

    @Autowired TestScenarioFactory factory;

    @Autowired InstitutionRepository institutionRepository;
    @Autowired InstitutionMemberRepository institutionMemberRepository;

    private String issueToken(String sub) {
        return mockOAuth2Server.issueToken("default", sub).serialize();
    }

    @BeforeEach
    void clearDatabase() {
        factory.reset();
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // = ENDPOINT: POST /institutions =
    // ─────────────────────────────────────────────────────────────────────────────

    @Nested
    class PostInstitutionTests {

        private ResponseEntity<InstitutionDto> postInstitution(
                String token, CreateInstitutionRequest request) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.postForEntity(
                    "/institutions", new HttpEntity<>(request, headers), InstitutionDto.class);
        }

        private ResponseEntity<String> postInstitutionRaw(String token, String json) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            return restTemplate.postForEntity(
                    "/institutions", new HttpEntity<>(json, headers), String.class);
        }

        @Test
        void shouldReturn201_andPersistInstitution_andSetCreatorRole_whenValidTokenAndRequest() {
            var scenario = factory.newScenario().createUser("sub-creator").build();
            var token = issueToken("sub-creator");
            var userId = scenario.getUser("sub-creator").getId();

            CreateInstitutionRequest req = new CreateInstitutionRequest("Goethe");
            var response = postInstitution(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getName()).isEqualTo("Goethe");

            var institutions = institutionRepository.findAll();
            assertThat(institutions).hasSize(1);
            assertThat(institutions.get(0).getName()).isEqualTo("Goethe");

            var institutionId = institutions.get(0).getId();

            var members = institutionMemberRepository.findAll();
            assertThat(members).hasSize(1);
            assertThat(members.get(0).getId().getUserId()).isEqualTo(userId);
            assertThat(members.get(0).getId().getInstitutionId()).isEqualTo(institutionId);
            assertThat(members.get(0).getRole()).isEqualTo(InstitutionRole.CREATOR);
        }

        @Test
        void shouldReturn409_whenUserAlreadyInInstitution() {
            factory.newScenario()
                    .createUser("sub-in")
                    .createInstitution("Goethe")
                    .addMember("sub-in", InstitutionRole.MEMBER);

            var token = issueToken("sub-in");

            var req = new CreateInstitutionRequest("SAG Villa Ballester");
            var response = postInstitution(token, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Nested
        class Validation {

            String token;

            @BeforeEach
            void setupToken() {
                factory.newScenario().createUser("sub-val");
                token = issueToken("sub-val");
            }

            @Test
            void shouldReject_whenNameBlank() {
                var req = new CreateInstitutionRequest(" ");
                var response = postInstitution(token, req);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReject_whenNameTooLong() {
                var name = "a".repeat(101);
                var req = new CreateInstitutionRequest(name);
                var response = postInstitution(token, req);

                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }

            @Test
            void shouldReject_whenNameNull() {
                String json = "{\"name\":null}";
                var response = postInstitutionRaw(token, json);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            }
        }
    }

    // -─────────────────────────────────────────────────────────────────────────────
    // = ENDPOINT: GET /institutions/{id} =
    // -─────────────────────────────────────────────────────────────────────────────

    @Nested
    class GetInstitutionTests {

        private ResponseEntity<InstitutionDto> getInstitution(String token, long id) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            return restTemplate.exchange(
                    "/institutions/" + id, HttpMethod.GET, entity, InstitutionDto.class);
        }

        @Test
        void shouldReturn200_whenRequesterIsMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-ok")
                            .createInstitution("Goethe")
                            .addMember("sub-ok", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-ok");
            long institutionId = scenario.institution().getId();

            var response = getInstitution(token, institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getName()).isEqualTo("Goethe");
            assertThat(response.getBody().getId()).isEqualTo(institutionId);
        }

        @Test
        void shouldReturn404_whenRequesterIsNotMember() {
            factory.newScenario().createUser("sub-not-member").build();

            var otherScenario =
                    factory.newScenario()
                            .createUser("sub-member")
                            .createInstitution("Goethe")
                            .addMember("sub-member", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-not-member");
            long institutionId = otherScenario.institution().getId();

            var response = getInstitution(token, institutionId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-missing");

            String token = issueToken("sub-missing");

            var response = getInstitution(token, 1);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    // -─────────────────────────────────────────────────────────────────────────────
    // = ENDPOINT: PUT /institutions/{id} =
    // -─────────────────────────────────────────────────────────────────────────────

    @Nested
    class PutInstitutionTests {

        private ResponseEntity<InstitutionDto> putInstitution(
                String token, long id, UpdateInstitutionRequest body) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<UpdateInstitutionRequest> entity = new HttpEntity<>(body, headers);
            return restTemplate.exchange(
                    "/institutions/" + id, HttpMethod.PUT, entity, InstitutionDto.class);
        }

        private ResponseEntity<String> putInstitutionRaw(String token, long id, String json) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(json, headers);
            return restTemplate.exchange(
                    "/institutions/" + id, HttpMethod.PUT, entity, String.class);
        }

        @Test
        void shouldReturn200_andUpdateInstitution_whenAdmin() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Goethe")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-admin");
            long id = scenario.institution().getId();
            var req = new UpdateInstitutionRequest("SAG Villa Ballester");

            var response = putInstitution(token, id, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getName()).isEqualTo("SAG Villa Ballester");
            assertThat(response.getBody().getId()).isEqualTo(id);
        }

        @Test
        void shouldReturn403_whenUserIsNotAdminButIsMember() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-not-admin")
                            .createInstitution("Goethe")
                            .addMember("sub-not-admin", InstitutionRole.MEMBER)
                            .build();

            String token = issueToken("sub-not-admin");
            var req = new UpdateInstitutionRequest("SAG Villa Ballester");

            var response = putInstitution(token, scenario.institution().getId(), req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        @Test
        void shouldReturn404_whenUserIsNotMemberOfInstitution() {
            factory.newScenario().createUser("sub-outsider").build();

            var scenario =
                    factory.newScenario()
                            .createUser("sub-admin")
                            .createInstitution("Goethe")
                            .addMember("sub-admin", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-outsider");
            var req = new UpdateInstitutionRequest("SAG Villa Ballester");

            var response = putInstitution(token, scenario.institution().getId(), req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn404_whenInstitutionDoesNotExist() {
            factory.newScenario().createUser("sub-missing");

            String token = issueToken("sub-missing");
            var req = new UpdateInstitutionRequest("Ghost Org");

            var response = putInstitution(token, 999999L, req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void shouldReturn400_whenNameTooLong() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-val")
                            .createInstitution("Goethe")
                            .addMember("sub-val", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-val");
            String longName = "a".repeat(101);
            var req = new UpdateInstitutionRequest(longName);

            var response = putInstitution(token, scenario.institution().getId(), req);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        void shouldReturn400_whenNameIsNull() {
            var scenario =
                    factory.newScenario()
                            .createUser("sub-val")
                            .createInstitution("Goethe")
                            .addMember("sub-val", InstitutionRole.ADMIN)
                            .build();

            String token = issueToken("sub-val");

            String json = "{\"name\":null}";

            var response = putInstitutionRaw(token, scenario.institution().getId(), json);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }
}
