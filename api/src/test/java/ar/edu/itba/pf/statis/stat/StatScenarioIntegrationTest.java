package ar.edu.itba.pf.statis.stat;

import static org.assertj.core.api.Assertions.assertThat;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.stat.dto.*;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamRepository;
import ar.edu.itba.pf.statis.testsupport.MatchEventsTestLoader;
import ar.edu.itba.pf.statis.testsupport.config.MockOAuth2ServerInitializer;
import ar.edu.itba.pf.statis.testsupport.config.PostgresContainerConfig;
import ar.edu.itba.pf.statis.testsupport.util.TestScenarioFactory;
import ar.edu.itba.pf.statis.testsupport.util.TokenHelper;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserRepository;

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
@Import({ MatchEventsTestLoader.class, PostgresContainerConfig.class })
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ContextConfiguration(initializers = { MockOAuth2ServerInitializer.class })
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StatScenarioIntegrationTest {

    @Autowired
    private StatTestClient statTestClient;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenHelper tokenHelper;

    @Autowired
    protected TestScenarioFactory factory;

    static Stream<Arguments> matchAssignmentArgs() {
        List<Long> matchIds = MatchEventsTestLoader.MAIN_MATCHES.stream().map(Match::getId).toList();
        List<String> subs = MatchEventsTestLoader.MAIN_USERS.stream().map(User::getSub).toList();
        return matchIds.stream()
                .flatMap(matchId -> subs.stream().map(sub -> Arguments.of(matchId, sub)));
    }

    @Nested
    class TeamStats {
        @Test
        void userFromOtherInstitutionCannotAccessTeamStats() {
            var scenario = factory.newScenario()
                    .createInstitution("Other Inst")
                    .createUser("outsider-sub")
                    .addMember("outsider-sub", InstitutionRole.ADMIN)
                    .build();

            String outsiderToken = tokenHelper.issueAccessToken("outsider-sub");

            Team team = MatchEventsTestLoader.MAIN_TEAM;
            Institution institution = MatchEventsTestLoader.MAIN_INSTITUTION;
            var response = statTestClient.getTeamStats(outsiderToken, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        void teamStatsShouldMatchExpected() {
            Team team = MatchEventsTestLoader.getTeam();
            Institution institution = MatchEventsTestLoader.getInstitution();
            String sub = MatchEventsTestLoader.MAIN_USERS
            String token = tokenHelper.issueAccessToken(sub);
            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getMatchesPlayed()).isEqualTo(5);
        }
    }

    @Nested
    class TeamMemberStats {
        @Test
        void userFromOtherInstitutionCannotAccessTeamMemberStats() {
            var scenario = factory.newScenario()
                    .createInstitution("Other Inst")
                    .createUser("outsider-sub2")
                    .addMember(
                            "outsider-sub2",
                            ar.edu.itba.pf.statis.institution.membership.InstitutionRole.ADMIN)
                    .build();
            User outsider = scenario.getUser("outsider-sub2");
            String outsiderToken = tokenHelper.issueAccessToken("outsider-sub2");
            Team team = MatchEventsTestLoader.getTeam();
            Institution institution = MatchEventsTestLoader.getInstitution();
            String sub = MatchEventsTestLoader.userSubs().findFirst().orElseThrow();
            User member = userRepository.findBySub(sub).orElseThrow();
            var response = statTestClient.getTeamMemberStats(
                    outsiderToken, institution.getId(), team.getId(), member.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @ParameterizedTest
        @MethodSource("ar.edu.itba.pf.statis.testsupport.MatchEventsTestLoader#userSubs")
        void teamMemberStatsShouldMatchExpected(String sub) {
            User user = userRepository.findBySub(sub).orElseThrow();
            Team team = MatchEventsTestLoader.getTeam();
            Institution institution = MatchEventsTestLoader.getInstitution();
            String token = tokenHelper.issueAccessToken(sub);
            var response = statTestClient.getTeamMemberStats(
                    token, institution.getId(), team.getId(), user.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            TeamMemberStatsDto body = response.getBody();
            assertThat(body).isNotNull();
            MatchEventsTestLoader.ExpectedStats expected = MatchEventsTestLoader.EXPECTED_STATS.get(sub);
            assertThat(body.getMatchesPlayed()).isEqualTo(expected.matchesPlayed());
            assertThat(body.getGoals()).isEqualTo(expected.goals());
            assertThat(body.getShots()).isEqualTo(expected.shots());
            // Add more assertions for all fields as needed
        }
    }

    @Nested
    class MatchStats {
        @Test
        void userFromOtherInstitutionCannotAccessMatchStats() {
            var scenario = factory.newScenario()
                    .createInstitution("Other Inst")
                    .createUser("outsider-sub3")
                    .addMember(
                            "outsider-sub3",
                            ar.edu.itba.pf.statis.institution.membership.InstitutionRole.ADMIN)
                    .build();
            User outsider = scenario.getUser("outsider-sub3");
            String outsiderToken = tokenHelper.issueAccessToken("outsider-sub3");
            Team team = MatchEventsTestLoader.getTeam();
            Institution institution = MatchEventsTestLoader.getInstitution();
            Long matchId = MatchEventsTestLoader.matchIds().findFirst().orElseThrow();
            var response = statTestClient.getMatchStats(
                    outsiderToken, institution.getId(), team.getId(), matchId);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @ParameterizedTest
        @MethodSource("ar.edu.itba.pf.statis.testsupport.MatchEventsTestLoader#matchIds")
        void matchStatsShouldBeAccessible(Long matchId) {
            Team team = MatchEventsTestLoader.getTeam();
            Institution institution = MatchEventsTestLoader.getInstitution();
            String sub = MatchEventsTestLoader.userSubs().findFirst().orElseThrow();
            String token = tokenHelper.issueAccessToken(sub);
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
            var scenario = factory.newScenario()
                    .createInstitution("Other Inst")
                    .createUser("outsider-sub4")
                    .addMember(
                            "outsider-sub4",
                            ar.edu.itba.pf.statis.institution.membership.InstitutionRole.ADMIN)
                    .build();
            User outsider = scenario.getUser("outsider-sub4");
            String outsiderToken = tokenHelper.issueAccessToken("outsider-sub4");
            Team team = MatchEventsTestLoader.getTeam();
            Institution institution = MatchEventsTestLoader.getInstitution();
            Long matchId = MatchEventsTestLoader.matchIds().findFirst().orElseThrow();
            String sub = MatchEventsTestLoader.userSubs().findFirst().orElseThrow();
            User member = userRepository.findBySub(sub).orElseThrow();
            var response = statTestClient.getMatchAssignmentStats(
                    outsiderToken,
                    institution.getId(),
                    team.getId(),
                    matchId,
                    member.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @ParameterizedTest
        @MethodSource("ar.edu.itba.pf.statis.testsupport.MatchEventsTestLoader#matchAssignmentArgs")
        void matchAssignmentStatsShouldBeAccessible(Long matchId, String sub) {
            User user = userRepository.findBySub(sub).orElseThrow();
            Team team = MatchEventsTestLoader.getTeam();
            Institution institution = MatchEventsTestLoader.getInstitution();
            String token = tokenHelper.issueAccessToken(sub);
            var response = statTestClient.getMatchAssignmentStats(
                    token, institution.getId(), team.getId(), matchId, user.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            MatchAssignmentStatsDto body = response.getBody();
            assertThat(body).isNotNull();
            // Add assertions for fields as needed
        }
    }
}
