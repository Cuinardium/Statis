package ar.edu.itba.pf.statis.stat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        void teamMatchResultsShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedMainTeamStatsDto();

            assertThat(body.getMatchesPlayed()).isEqualTo(expected.getMatchesPlayed());
            assertThat(body.getDraws()).isEqualTo(expected.getDraws());
            assertThat(body.getWins()).isEqualTo(expected.getWins());
            assertThat(body.getLosses()).isEqualTo(expected.getLosses());
        }

        @Test
        void teamShotZoneStatsShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedMainTeamStatsDto();
            List<ShotZoneStats> actual = body.getShotZoneStats();
            List<ShotZoneStats> exp = expected.getShotZoneStats();
            assertThat(actual).hasSameSizeAs(exp);

            Map<Object, Long> actualGoalsMap = new HashMap<>();
            Map<Object, Long> actualMissesMap = new HashMap<>();

            for (ShotZoneStats sz : actual) {
                actualGoalsMap.put(sz.getShotZone(), sz.getGoals());
                actualMissesMap.put(sz.getShotZone(), sz.getMisses());
            }

            for (ShotZoneStats sz : exp) {
                assertThat(actualGoalsMap).containsKey(sz.getShotZone());
                assertThat(actualGoalsMap.get(sz.getShotZone())).isEqualTo(sz.getGoals());

                assertThat(actualMissesMap).containsKey(sz.getShotZone());
                assertThat(actualMissesMap.get(sz.getShotZone())).isEqualTo(sz.getMisses());
            }
        }

        @Test
        void teamShotResultStatsShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedMainTeamStatsDto();
            List<ShotResultStats> actual = body.getShotResultStats();
            List<ShotResultStats> exp = expected.getShotResultStats();
            assertThat(actual).hasSameSizeAs(exp);

            Map<Object, Long> actualGoalsMap = new HashMap<>();
            Map<Object, Long> actualMissesMap = new HashMap<>();

            for (ShotResultStats sz : actual) {
                actualGoalsMap.put(sz.getShotResult(), sz.getGoals());
                actualMissesMap.put(sz.getShotResult(), sz.getMisses());
            }

            for (ShotResultStats sz : exp) {
                assertThat(actualGoalsMap).containsKey(sz.getShotResult());
                assertThat(actualGoalsMap.get(sz.getShotResult())).isEqualTo(sz.getGoals());

                assertThat(actualMissesMap).containsKey(sz.getShotResult());
                assertThat(actualMissesMap.get(sz.getShotResult())).isEqualTo(sz.getMisses());
            }
        }

        @Test
        void teamGoalkeeperSavesPerShotZoneShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedMainTeamStatsDto();
            List<GoalkeeperSavesPerShotZone> actual = body.getGoalkeeperSavesPerShotZone();
            List<GoalkeeperSavesPerShotZone> exp = expected.getGoalkeeperSavesPerShotZone();
            assertThat(actual).hasSameSizeAs(exp);

            Map<Object, Long> actualSaves = new HashMap<>();
            Map<Object, Long> actualAllowed = new HashMap<>();

            for (GoalkeeperSavesPerShotZone sz : actual) {
                actualSaves.put(sz.getShotZone(), sz.getSaves());
                actualAllowed.put(sz.getShotZone(), sz.getGoalsAllowed());
            }

            for (GoalkeeperSavesPerShotZone sz : exp) {
                assertThat(actualSaves).containsKey(sz.getShotZone());
                assertThat(actualSaves.get(sz.getShotZone())).isEqualTo(sz.getSaves());

                assertThat(actualAllowed).containsKey(sz.getShotZone());
                assertThat(actualAllowed.get(sz.getShotZone())).isEqualTo(sz.getGoalsAllowed());
            }
        }

        @Test
        void teamGoalkeeperSavesPerShotResultShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedMainTeamStatsDto();
            List<GoalkeeperSavesPerShotResult> actual = body.getGoalkeeperSavesPerShotResult();
            List<GoalkeeperSavesPerShotResult> exp = expected.getGoalkeeperSavesPerShotResult();
            assertThat(actual).hasSameSizeAs(exp);

            Map<Object, Long> actualSaves = new HashMap<>();
            Map<Object, Long> actualAllowed = new HashMap<>();

            for (GoalkeeperSavesPerShotResult sz : actual) {
                actualSaves.put(sz.getShotResult(), sz.getSaves());
                actualAllowed.put(sz.getShotResult(), sz.getGoalsAllowed());
            }

            for (GoalkeeperSavesPerShotResult sz : exp) {
                assertThat(actualSaves).containsKey(sz.getShotResult());
                assertThat(actualSaves.get(sz.getShotResult())).isEqualTo(sz.getSaves());

                assertThat(actualAllowed).containsKey(sz.getShotResult());
                assertThat(actualAllowed.get(sz.getShotResult())).isEqualTo(sz.getGoalsAllowed());
            }

        }

        @Test
        void teamFoulCountShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedMainTeamStatsDto();
            List<FoulCount> actual = body.getFoulCount();
            List<FoulCount> exp = expected.getFoulCount();
            assertThat(actual).hasSameSizeAs(exp);
            Map<Object, Long> actualMap = new HashMap<>();
            for (FoulCount fc : actual) {
                actualMap.put(fc.getFoulType(), fc.getCount());
            }
            for (FoulCount fc : exp) {
                assertThat(actualMap).containsKey(fc.getFoulType());
                assertThat(actualMap.get(fc.getFoulType())).isEqualTo(fc.getCount());
            }
        }

        @Test
        void teamTurnoverPerMatchShouldMatchExpected() {
            Team team = StatIntegrationTestScenario.MAIN_TEAM;
            Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
            String sub = StatIntegrationTestScenario.MEMBER_SUB;
            String token = tokenHelper.issueAccessToken(sub);

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedMainTeamStatsDto();
            assertThat(body.getTurnoverPerMatch()).isCloseTo(expected.getTurnoverPerMatch(), within(0.01));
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
         void teamMemberGoalsShouldMatchExpected(Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getTeamMemberStats(
                     token, institution.getId(), team.getId(), userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             TeamMemberStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedTeamMemberStatsDto(userId);
             assertThat(body.getGoals()).isEqualTo(expected.getGoals());
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#memberArgs")
         void teamMemberShotZoneStatsShouldMatchExpected(Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getTeamMemberStats(
                     token, institution.getId(), team.getId(), userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             TeamMemberStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedTeamMemberStatsDto(userId);
             assertThat(body.getShotZoneStats()).hasSameSizeAs(expected.getShotZoneStats());
             for (ShotZoneStats sz : body.getShotZoneStats()) {
                 assertThat(expected.getShotZoneStats()).anySatisfy(e -> {
                     assertThat(e.getShotZone()).isEqualTo(sz.getShotZone());
                     assertThat(e.getGoals()).isEqualTo(sz.getGoals());
                     assertThat(e.getMisses()).isEqualTo(sz.getMisses());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#memberArgs")
         void teamMemberShotResultStatsShouldMatchExpected(Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getTeamMemberStats(
                     token, institution.getId(), team.getId(), userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             TeamMemberStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedTeamMemberStatsDto(userId);
             assertThat(body.getShotResultStats()).hasSameSizeAs(expected.getShotResultStats());
             for (ShotResultStats sr : body.getShotResultStats()) {
                 assertThat(expected.getShotResultStats()).anySatisfy(e -> {
                     assertThat(e.getShotResult()).isEqualTo(sr.getShotResult());
                     assertThat(e.getGoals()).isEqualTo(sr.getGoals());
                     assertThat(e.getMisses()).isEqualTo(sr.getMisses());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#memberArgs")
         void teamMemberGoalkeeperSavesPerShotZoneShouldMatchExpected(Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getTeamMemberStats(
                     token, institution.getId(), team.getId(), userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             TeamMemberStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedTeamMemberStatsDto(userId);
             assertThat(body.getGoalkeeperSavesPerShotZone()).hasSameSizeAs(expected.getGoalkeeperSavesPerShotZone());
             for (GoalkeeperSavesPerShotZone gz : body.getGoalkeeperSavesPerShotZone()) {
                 assertThat(expected.getGoalkeeperSavesPerShotZone()).anySatisfy(e -> {
                     assertThat(e.getShotZone()).isEqualTo(gz.getShotZone());
                     assertThat(e.getSaves()).isEqualTo(gz.getSaves());
                     assertThat(e.getGoalsAllowed()).isEqualTo(gz.getGoalsAllowed());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#memberArgs")
         void teamMemberGoalkeeperSavesPerShotResultShouldMatchExpected(Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getTeamMemberStats(
                     token, institution.getId(), team.getId(), userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             TeamMemberStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedTeamMemberStatsDto(userId);
             assertThat(body.getGoalkeeperSavesPerShotResult()).hasSameSizeAs(expected.getGoalkeeperSavesPerShotResult());
             for (GoalkeeperSavesPerShotResult gr : body.getGoalkeeperSavesPerShotResult()) {
                 assertThat(expected.getGoalkeeperSavesPerShotResult()).anySatisfy(e -> {
                     assertThat(e.getShotResult()).isEqualTo(gr.getShotResult());
                     assertThat(e.getSaves()).isEqualTo(gr.getSaves());
                     assertThat(e.getGoalsAllowed()).isEqualTo(gr.getGoalsAllowed());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#memberArgs")
         void teamMemberMatchesPlayedShouldMatchExpected(Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getTeamMemberStats(
                     token, institution.getId(), team.getId(), userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             TeamMemberStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedTeamMemberStatsDto(userId);
             assertThat(body.getMatchesPlayed()).isEqualTo(expected.getMatchesPlayed());
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#memberArgs")
         void teamMemberFoulCountShouldMatchExpected(Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getTeamMemberStats(
                     token, institution.getId(), team.getId(), userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             TeamMemberStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedTeamMemberStatsDto(userId);
             assertThat(body.getFoulCount()).hasSameSizeAs(expected.getFoulCount());
             for (FoulCount fc : body.getFoulCount()) {
                 assertThat(expected.getFoulCount()).anySatisfy(e -> {
                     assertThat(e.getFoulType()).isEqualTo(fc.getFoulType());
                     assertThat(e.getCount()).isEqualTo(fc.getCount());
                 });
             }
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

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
         void matchShotZoneStatsShouldMatchExpected(Long matchId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);
             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

             MatchStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchStatsDto expected = StatIntegrationTestScenario.getExpectedMatchStatsDto(matchId);
             List<ShotZoneStats> actual = body.getShotZoneStats();
             List<ShotZoneStats> exp = expected.getShotZoneStats();
             assertThat(actual).hasSameSizeAs(exp);

             Map<Object, Long> actualGoalsMap = new HashMap<>();
             Map<Object, Long> actualMissesMap = new HashMap<>();

             for (ShotZoneStats sz : actual) {
                 actualGoalsMap.put(sz.getShotZone(), sz.getGoals());
                 actualMissesMap.put(sz.getShotZone(), sz.getMisses());
             }

             for (ShotZoneStats sz : exp) {
                 assertThat(actualGoalsMap).containsKey(sz.getShotZone());
                 assertThat(actualGoalsMap.get(sz.getShotZone())).isEqualTo(sz.getGoals());

                 assertThat(actualMissesMap).containsKey(sz.getShotZone());
                 assertThat(actualMissesMap.get(sz.getShotZone())).isEqualTo(sz.getMisses());
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
         void matchShotResultStatsShouldMatchExpected(Long matchId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);
             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

             MatchStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchStatsDto expected = StatIntegrationTestScenario.getExpectedMatchStatsDto(matchId);
             List<ShotResultStats> actual = body.getShotResultStats();
             List<ShotResultStats> exp = expected.getShotResultStats();
             assertThat(actual).hasSameSizeAs(exp);

             Map<Object, Long> actualGoalsMap = new HashMap<>();
             Map<Object, Long> actualMissesMap = new HashMap<>();

             for (ShotResultStats sz : actual) {
                 actualGoalsMap.put(sz.getShotResult(), sz.getGoals());
                 actualMissesMap.put(sz.getShotResult(), sz.getMisses());
             }

             for (ShotResultStats sz : exp) {
                 assertThat(actualGoalsMap).containsKey(sz.getShotResult());
                 assertThat(actualGoalsMap.get(sz.getShotResult())).isEqualTo(sz.getGoals());

                 assertThat(actualMissesMap).containsKey(sz.getShotResult());
                 assertThat(actualMissesMap.get(sz.getShotResult())).isEqualTo(sz.getMisses());
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
         void matchGoalkeeperSavesPerShotZoneShouldMatchExpected(Long matchId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);
             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

             MatchStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchStatsDto expected = StatIntegrationTestScenario.getExpectedMatchStatsDto(matchId);
             List<GoalkeeperSavesPerShotZone> actual = body.getGoalkeeperSavesPerShotZone();
             List<GoalkeeperSavesPerShotZone> exp = expected.getGoalkeeperSavesPerShotZone();
             assertThat(actual).hasSameSizeAs(exp);

             Map<Object, Long> actualSaves = new HashMap<>();
             Map<Object, Long> actualAllowed = new HashMap<>();

             for (GoalkeeperSavesPerShotZone sz : actual) {
                 actualSaves.put(sz.getShotZone(), sz.getSaves());
                 actualAllowed.put(sz.getShotZone(), sz.getGoalsAllowed());
             }

             for (GoalkeeperSavesPerShotZone sz : exp) {
                 assertThat(actualSaves).containsKey(sz.getShotZone());
                 assertThat(actualSaves.get(sz.getShotZone())).isEqualTo(sz.getSaves());

                 assertThat(actualAllowed).containsKey(sz.getShotZone());
                 assertThat(actualAllowed.get(sz.getShotZone())).isEqualTo(sz.getGoalsAllowed());
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
         void matchGoalkeeperSavesPerShotResultShouldMatchExpected(Long matchId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);
             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

             MatchStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchStatsDto expected = StatIntegrationTestScenario.getExpectedMatchStatsDto(matchId);
             List<GoalkeeperSavesPerShotResult> actual = body.getGoalkeeperSavesPerShotResult();
             List<GoalkeeperSavesPerShotResult> exp = expected.getGoalkeeperSavesPerShotResult();
             assertThat(actual).hasSameSizeAs(exp);

             Map<Object, Long> actualSaves = new HashMap<>();
             Map<Object, Long> actualAllowed = new HashMap<>();

             for (GoalkeeperSavesPerShotResult sz : actual) {
                 actualSaves.put(sz.getShotResult(), sz.getSaves());
                 actualAllowed.put(sz.getShotResult(), sz.getGoalsAllowed());
             }

             for (GoalkeeperSavesPerShotResult sz : exp) {
                 assertThat(actualSaves).containsKey(sz.getShotResult());
                 assertThat(actualSaves.get(sz.getShotResult())).isEqualTo(sz.getSaves());

                 assertThat(actualAllowed).containsKey(sz.getShotResult());
                 assertThat(actualAllowed.get(sz.getShotResult())).isEqualTo(sz.getGoalsAllowed());
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
         void matchFoulCountShouldMatchExpected(Long matchId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);
             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

             MatchStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchStatsDto expected = StatIntegrationTestScenario.getExpectedMatchStatsDto(matchId);
             List<FoulCount> actual = body.getFoulCount();
             List<FoulCount> exp = expected.getFoulCount();
             assertThat(actual).hasSameSizeAs(exp);
             Map<Object, Long> actualMap = new HashMap<>();
             for (FoulCount fc : actual) {
                 actualMap.put(fc.getFoulType(), fc.getCount());
             }
             for (FoulCount fc : exp) {
                 assertThat(actualMap).containsKey(fc.getFoulType());
                 assertThat(actualMap.get(fc.getFoulType())).isEqualTo(fc.getCount());
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
         void matchTurnoverCountShouldMatchExpected(Long matchId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);
             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

             MatchStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchStatsDto expected = StatIntegrationTestScenario.getExpectedMatchStatsDto(matchId);
             List<TurnoverCount> actual = body.getTurnovers();
             List<TurnoverCount> exp = expected.getTurnovers();
             assertThat(actual).hasSameSizeAs(exp);
             Map<Object, Long> actualMap = new HashMap<>();
             for (TurnoverCount tc : actual) {
                 actualMap.put(tc.getReason(), tc.getCount());
             }
             for (TurnoverCount tc : exp) {
                 assertThat(actualMap).containsKey(tc.getReason());
                 assertThat(actualMap.get(tc.getReason())).isEqualTo(tc.getCount());
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchArgs")
         void matchScoreShouldMatchExpected(Long matchId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchStats(token, institution.getId(), team.getId(), matchId);
             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

             MatchStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchStatsDto expected = StatIntegrationTestScenario.getExpectedMatchStatsDto(matchId);
             assertThat(body.getHomeGoals()).isEqualTo(expected.getHomeGoals());
             assertThat(body.getAwayGoals()).isEqualTo(expected.getAwayGoals());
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

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
         void matchAssignmentGoalsShouldMatchExpected(Long matchId, Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchAssignmentStats(
                     token, institution.getId(), team.getId(), matchId, userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             MatchAssignmentStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedMatchAssignmentStatsDto(matchId, userId);
             assertThat(body.getGoals()).isEqualTo(expected.getGoals());
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
         void matchAssignmentShotZoneStatsShouldMatchExpected(Long matchId, Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchAssignmentStats(
                     token, institution.getId(), team.getId(), matchId, userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             MatchAssignmentStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedMatchAssignmentStatsDto(matchId, userId);
             assertThat(body.getShotZoneGoalPercentage()).hasSameSizeAs(expected.getShotZoneGoalPercentage());
             for (ShotZoneStats sz : body.getShotZoneGoalPercentage()) {
                 assertThat(expected.getShotZoneGoalPercentage()).anySatisfy(e -> {
                     assertThat(e.getShotZone()).isEqualTo(sz.getShotZone());
                     assertThat(e.getGoals()).isEqualTo(sz.getGoals());
                     assertThat(e.getMisses()).isEqualTo(sz.getMisses());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
         void matchAssignmentShotResultStatsShouldMatchExpected(Long matchId, Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchAssignmentStats(
                     token, institution.getId(), team.getId(), matchId, userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             MatchAssignmentStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedMatchAssignmentStatsDto(matchId, userId);
             assertThat(body.getShotResultGoalPercentage()).hasSameSizeAs(expected.getShotResultGoalPercentage());
             for (ShotResultStats sr : body.getShotResultGoalPercentage()) {
                 assertThat(expected.getShotResultGoalPercentage()).anySatisfy(e -> {
                     assertThat(e.getShotResult()).isEqualTo(sr.getShotResult());
                     assertThat(e.getGoals()).isEqualTo(sr.getGoals());
                     assertThat(e.getMisses()).isEqualTo(sr.getMisses());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
         void matchAssignmentGoalkeeperSavesPerShotZoneShouldMatchExpected(Long matchId, Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchAssignmentStats(
                     token, institution.getId(), team.getId(), matchId, userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             MatchAssignmentStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedMatchAssignmentStatsDto(matchId, userId);
             assertThat(body.getGoalkeeperSavesPerShotZone()).hasSameSizeAs(expected.getGoalkeeperSavesPerShotZone());
             for (GoalkeeperSavesPerShotZone gz : body.getGoalkeeperSavesPerShotZone()) {
                 assertThat(expected.getGoalkeeperSavesPerShotZone()).anySatisfy(e -> {
                     assertThat(e.getShotZone()).isEqualTo(gz.getShotZone());
                     assertThat(e.getSaves()).isEqualTo(gz.getSaves());
                     assertThat(e.getGoalsAllowed()).isEqualTo(gz.getGoalsAllowed());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
         void matchAssignmentGoalkeeperSavesPerShotResultShouldMatchExpected(Long matchId, Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchAssignmentStats(
                     token, institution.getId(), team.getId(), matchId, userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             MatchAssignmentStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedMatchAssignmentStatsDto(matchId, userId);
             assertThat(body.getGoalkeeperSavesPerShotResult()).hasSameSizeAs(expected.getGoalkeeperSavesPerShotResult());
             for (GoalkeeperSavesPerShotResult gr : body.getGoalkeeperSavesPerShotResult()) {
                 assertThat(expected.getGoalkeeperSavesPerShotResult()).anySatisfy(e -> {
                     assertThat(e.getShotResult()).isEqualTo(gr.getShotResult());
                     assertThat(e.getSaves()).isEqualTo(gr.getSaves());
                     assertThat(e.getGoalsAllowed()).isEqualTo(gr.getGoalsAllowed());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
         void matchAssignmentFoulCountShouldMatchExpected(Long matchId, Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchAssignmentStats(
                     token, institution.getId(), team.getId(), matchId, userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             MatchAssignmentStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedMatchAssignmentStatsDto(matchId, userId);
             assertThat(body.getFoulCount()).hasSameSizeAs(expected.getFoulCount());
             for (FoulCount fc : body.getFoulCount()) {
                 assertThat(expected.getFoulCount()).anySatisfy(e -> {
                     assertThat(e.getFoulType()).isEqualTo(fc.getFoulType());
                     assertThat(e.getCount()).isEqualTo(fc.getCount());
                 });
             }
         }

         @ParameterizedTest
         @MethodSource("ar.edu.itba.pf.statis.stat.StatIntegrationTest#matchAssignmentArgs")
         void matchAssignmentTurnoverCountShouldMatchExpected(Long matchId, Long userId) {
             Team team = StatIntegrationTestScenario.MAIN_TEAM;
             Institution institution = StatIntegrationTestScenario.MAIN_INSTITUTION;
             String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.MEMBER_SUB);

             var response = statTestClient.getMatchAssignmentStats(
                     token, institution.getId(), team.getId(), matchId, userId);

             assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
             MatchAssignmentStatsDto body = response.getBody();
             assertThat(body).isNotNull();

             MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedMatchAssignmentStatsDto(matchId, userId);
             assertThat(body.getTurnovers()).hasSameSizeAs(expected.getTurnovers());
             for (TurnoverCount tc : body.getTurnovers()) {
                 assertThat(expected.getTurnovers()).anySatisfy(e -> {
                     assertThat(e.getReason()).isEqualTo(tc.getReason());
                     assertThat(e.getCount()).isEqualTo(tc.getCount());
                 });
             }
         }
    }

    @Nested
    class EmptyStatsTests {
        @Test
        void teamStatsWithNoEvents_shouldReturnAllZeros() {
            String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.EMPTY_MEMBER_SUB);
            Team team = StatIntegrationTestScenario.EMPTY_TEAM;
            Institution institution = StatIntegrationTestScenario.EMPTY_INSTITUTION;

            var response = statTestClient.getTeamStats(token, institution.getId(), team.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            TeamStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamStatsDto expected = StatIntegrationTestScenario.getExpectedEmptyTeamStatsDto();
            assertThat(body.getWins()).isEqualTo(expected.getWins());
            assertThat(body.getLosses()).isEqualTo(expected.getLosses());
            assertThat(body.getDraws()).isEqualTo(expected.getDraws());
            assertThat(body.getMatchesPlayed()).isEqualTo(expected.getMatchesPlayed());
            assertThat(body.getTurnoverPerMatch()).isEqualTo(expected.getTurnoverPerMatch());
            assertThat(body.getShotZoneStats()).isEmpty();
            assertThat(body.getShotResultStats()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotZone()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotResult()).isEmpty();
            assertThat(body.getFoulCount()).isEmpty();
        }

        @Test
        void teamMemberStatsWithNoEvents_shouldReturnAllZeros() {
            String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.EMPTY_MEMBER_SUB);
            Team team = StatIntegrationTestScenario.EMPTY_TEAM;
            Institution institution = StatIntegrationTestScenario.EMPTY_INSTITUTION;
            User member = StatIntegrationTestScenario.EMPTY_MEMBER;

            var response = statTestClient.getTeamMemberStats(
                    token, institution.getId(), team.getId(), member.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            TeamMemberStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            TeamMemberStatsDto expected = StatIntegrationTestScenario.getExpectedEmptyTeamMemberStatsDto();
            assertThat(body.getGoals()).isEqualTo(expected.getGoals());
            assertThat(body.getMatchesPlayed()).isEqualTo(expected.getMatchesPlayed());
            assertThat(body.getShotZoneStats()).isEmpty();
            assertThat(body.getShotResultStats()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotZone()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotResult()).isEmpty();
            assertThat(body.getFoulCount()).isEmpty();
        }

        @Test
        void matchStatsWithNoEvents_shouldReturnAllZeros() {
            String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.EMPTY_MEMBER_SUB);
            Team team = StatIntegrationTestScenario.EMPTY_TEAM;
            Institution institution = StatIntegrationTestScenario.EMPTY_INSTITUTION;
            Match match = StatIntegrationTestScenario.EMPTY_MATCH;

            var response = statTestClient.getMatchStats(
                    token, institution.getId(), team.getId(), match.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            MatchStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            MatchStatsDto expected = StatIntegrationTestScenario.getExpectedEmptyMatchStatsDto();
            assertThat(body.getHomeGoals()).isEqualTo(expected.getHomeGoals());
            assertThat(body.getAwayGoals()).isEqualTo(expected.getAwayGoals());
            assertThat(body.getShotZoneStats()).isEmpty();
            assertThat(body.getShotResultStats()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotZone()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotResult()).isEmpty();
            assertThat(body.getFoulCount()).isEmpty();
            assertThat(body.getTurnovers()).isEmpty();
        }

        @Test
        void matchAssignmentStatsWithNoEvents_shouldReturnAllZeros() {
            String token = tokenHelper.issueAccessToken(StatIntegrationTestScenario.EMPTY_MEMBER_SUB);
            Team team = StatIntegrationTestScenario.EMPTY_TEAM;
            Institution institution = StatIntegrationTestScenario.EMPTY_INSTITUTION;
            Match match = StatIntegrationTestScenario.EMPTY_MATCH;
            User player = StatIntegrationTestScenario.EMPTY_PLAYER;

            var response = statTestClient.getMatchAssignmentStats(
                    token, institution.getId(), team.getId(), match.getId(), player.getId());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            MatchAssignmentStatsDto body = response.getBody();
            assertThat(body).isNotNull();

            MatchAssignmentStatsDto expected = StatIntegrationTestScenario.getExpectedEmptyMatchAssignmentStatsDto();
            assertThat(body.getGoals()).isEqualTo(expected.getGoals());
            assertThat(body.getShotZoneGoalPercentage()).isEmpty();
            assertThat(body.getShotResultGoalPercentage()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotZone()).isEmpty();
            assertThat(body.getGoalkeeperSavesPerShotResult()).isEmpty();
            assertThat(body.getFoulCount()).isEmpty();
            assertThat(body.getTurnovers()).isEmpty();
        }
    }
}
