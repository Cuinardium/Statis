package ar.edu.itba.pf.statis.stat;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.stat.dto.*;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.testsupport.config.MockOAuth2ServerInitializer;
import ar.edu.itba.pf.statis.testsupport.config.PostgresContainerConfig;
import ar.edu.itba.pf.statis.testsupport.util.TestScenarioFactory;
import ar.edu.itba.pf.statis.testsupport.util.TokenHelper;
import ar.edu.itba.pf.statis.user.User;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.stream.Stream;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({ StatIntegrationTestScenario.class, PostgresContainerConfig.class })
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ContextConfiguration(initializers = { MockOAuth2ServerInitializer.class })
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StatIntegrationTest {

    @Autowired
    private StatTestClient statTestClient;
    @Autowired
    private TokenHelper tokenHelper;

    @Autowired
    protected TestScenarioFactory factory;

    static Stream<Arguments> matchArgs() {
        return StatIntegrationTestScenario.MAIN_MATCHES.stream().map(Match::getId).map(Arguments::of);
    }

    static Stream<Arguments> memberArgs() {
        return StatIntegrationTestScenario.MAIN_USERS.stream().map(User::getId).map(Arguments::of);
    }

    static Stream<Arguments> matchAssignmentArgs() {
        List<Long> matchIds = StatIntegrationTestScenario.MAIN_MATCHES.stream().map(Match::getId).toList();
        List<Long> playerIds = StatIntegrationTestScenario.MAIN_USERS.stream().map(User::getId).toList();
        return matchIds.stream()
                .flatMap(matchId -> playerIds.stream().map(id -> Arguments.of(matchId, id)));
    }

    @Nested
    class TeamStats {
        @Test
        void userFromOtherInstitutionCannotAccessTeamStats() {
            String outsiderToken = tokenHelper.issueAccessToken(StatIntegrationTestScenario.OUTSIDER_SUB);

            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            var response = statTestClient.getTeamStats(outsiderToken, institution.getId(), team.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void teamStatsShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            assertThat(body.getMatchesPlayed()).isEqualTo(5);
            assertThat(body.getDraws()).isEqualTo(5);
            assertThat(body.getWins()).isEqualTo(0);
            assertThat(body.getLosses()).isEqualTo(0);
        }
    }

    @Nested
    class TeamMemberStats {
        @Test
        void userFromOtherInstitutionCannotAccessTeamMemberStats() {
            String outsiderToken = tokenHelper.issueAccessToken(StatIntegrationTestScenario.OUTSIDER_SUB);
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            User member = StatIntegrationTestScenario.MAIN_USERS.getFirst();

            var response = statTestClient.getTeamMemberStats(
                    outsiderToken, institution.getId(), team.getId(), member.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @ParameterizedTest
        @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#memberArgs")
        void teamMemberStatsShouldMatchExpected(Long userId) {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

            var response = statTestClient.getTeamMemberStats(
                    token, institution.getId(), team.getId(), userId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            TeamMemberStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            // Add more assertions for all fields as needed
        }
    }

    @Nested
    class MatchStats {
        @Test
        void userFromOtherInstitutionCannotAccessMatchStats() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String outsiderToken = tokenHelper.issueAccessToken(StatIntegrationTestScenario.OUTSIDER_SUB);
            Long matchId = StatIntegrationTestScenario.MAIN_MATCHES.getFirst().getId();

            var response = statTestClient.getMatchStats(
                    outsiderToken, institution.getId(), team.getId(), matchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @ParameterizedTest
        @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
        void matchStatsShouldBeAccessible(Long matchId) {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

            var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            MatchStatsDto body = response.getBody();
            assertThat(body).isNotNull();
            // Add assertions for fields as needed
        }
    }

    @Nested
    class MatchAssignmentStats {
        @Test
        void userFromOtherInstitutionCannotAccessMatchAssignmentStats() {
            String outsiderToken = tokenHelper.issueAccessToken(StatIntegrationTestScenario.OUTSIDER_SUB);
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            Long matchId = StatIntegrationTestScenario.MAIN_MATCHES.getFirst().getId();
            Long memberId = StatIntegrationTestScenario.MAIN_USERS.getFirst().getId();

            var response = statTestClient.getMatchAssignmentStats(
                    outsiderToken,
                    institution.getId(),
                    team.getId(),
                    matchId,
                    memberId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @ParameterizedTest
        @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
        void matchAssignmentStatsShouldBeAccessible(Long matchId, Long userId) {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

            var response = statTestClient.getMatchAssignmentStats(
                    token, institution.getId(), team.getId(), matchId, userId);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            MatchAssignmentStatsDto body = response.getBody();
            assertThat(body).isNotNull();
            // Add assertions for fields as needed
        }
    }
}
