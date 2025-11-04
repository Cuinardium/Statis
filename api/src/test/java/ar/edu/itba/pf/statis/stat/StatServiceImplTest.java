package ar.edu.itba.pf.statis.stat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.event.enums.FoulType;
import ar.edu.itba.pf.statis.match.event.enums.ShotResult;
import ar.edu.itba.pf.statis.match.event.enums.TurnoverReason;
import ar.edu.itba.pf.statis.match.event.enums.Zone;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.stat.dto.*;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.TeamMember;
import ar.edu.itba.pf.statis.team.membership.TeamMemberService;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class StatServiceImplTest {

    private static final Long TEST_INSTITUTION_ID = 1L;
    private static final Long TEST_TEAM_ID = 2L;
    private static final Long TEST_MEMBER_ID = 3L;
    private static final Long TEST_REQUESTER_ID = 4L;
    private static final Long TEST_MATCH_ID = 5L;
    private static final Long TEST_PLAYER_ID = 6L;

    @Mock private StatRepository statRepository;

    @Mock private TeamService teamService;

    @Mock private TeamMemberService teamMemberService;

    @Mock private MatchService matchService;

    @Mock private AccessControlService accessControlService;

    @InjectMocks private StatServiceImpl statService;

    private Team createTestTeam() {
        Team team = new Team();
        team.setId(TEST_TEAM_ID);
        return team;
    }

    private Match createTestMatch() {
        Match match = new Match();
        match.setId(TEST_MATCH_ID);
        match.setTeam(createTestTeam());
        return match;
    }

    // ========== GET TEAM STATS ==========

    @Test
    public void getTeamStats_shouldThrowTeamNotFoundException_whenTeamNotFound() {
        // 1. Preconditions
        when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.empty());

        // 2. Exercise class under test & 3. Assertions
        assertThrows(
                TeamNotFoundException.class,
                () ->
                        statService.getTeamStats(
                                TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID));

        verify(statRepository, never()).findTeamMatchResults(anyLong());
    }

    @Test
    public void getTeamStats_shouldReturnTeamStats_whenTeamExists() {
        // 1. Preconditions
        Team team = createTestTeam();
        when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(team));

        TeamMatchResultCount matchResults = new TeamMatchResultCount(5L, 3L, 2L, 10L);
        when(statRepository.findTeamMatchResults(TEST_TEAM_ID)).thenReturn(matchResults);

        List<ShotZoneStats> shotZoneStats = List.of(new ShotZoneStats(Zone.INTERIOR_CENTER, 3L, 2L));
        when(statRepository.findShotZoneStatsByTeam(TEST_TEAM_ID)).thenReturn(shotZoneStats);

        List<ShotResultStats> shotResultStats =
                List.of(new ShotResultStats(ShotResult.CENTER, 3L, 2L));
        when(statRepository.findShotResultStatsByTeam(TEST_TEAM_ID)).thenReturn(shotResultStats);

        List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
                List.of(new GoalkeeperSavesPerShotZone(Zone.INTERIOR_CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByTeam(TEST_TEAM_ID))
                .thenReturn(goalkeeperSavesPerShotZone);

        List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
                List.of(new GoalkeeperSavesPerShotResult(ShotResult.CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByTeam(TEST_TEAM_ID))
                .thenReturn(goalkeeperSavesPerShotResult);

        List<FoulCount> foulCount = List.of(new FoulCount(FoulType.FOUL, 5L));
        when(statRepository.findFoulCountByTeam(TEST_TEAM_ID)).thenReturn(foulCount);

        when(statRepository.findTurnoversByTeam(TEST_TEAM_ID)).thenReturn(20);

        // 2. Exercise class under test
        TeamStatsDto result =
                statService.getTeamStats(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(5, result.getWins());
        assertEquals(3, result.getLosses());
        assertEquals(2, result.getDraws());
        assertEquals(10, result.getMatchesPlayed());
        assertEquals(shotZoneStats, result.getShotZoneStats());
        assertEquals(shotResultStats, result.getShotResultStats());
        assertEquals(goalkeeperSavesPerShotZone, result.getGoalkeeperSavesPerShotZone());
        assertEquals(goalkeeperSavesPerShotResult, result.getGoalkeeperSavesPerShotResult());
        assertEquals(foulCount, result.getFoulCount());
        assertEquals(2.0, result.getTurnoverPerMatch(), 0.01);

        verify(statRepository).findTeamMatchResults(TEST_TEAM_ID);
        verify(statRepository).findShotZoneStatsByTeam(TEST_TEAM_ID);
        verify(statRepository).findShotResultStatsByTeam(TEST_TEAM_ID);
        verify(statRepository).findGoalkeeperSavesPercentagePerShotZoneByTeam(TEST_TEAM_ID);
        verify(statRepository).findGoalkeeperSavesPercentagePerShotResultByTeam(TEST_TEAM_ID);
        verify(statRepository).findFoulCountByTeam(TEST_TEAM_ID);
        verify(statRepository).findTurnoversByTeam(TEST_TEAM_ID);
    }

    @Test
    public void getTeamStats_shouldHandleZeroMatchesPlayed_whenNoMatches() {
        // 1. Preconditions
        Team team = createTestTeam();
        when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(team));

        TeamMatchResultCount matchResults = new TeamMatchResultCount(0L, 0L, 0L, 0L);
        when(statRepository.findTeamMatchResults(TEST_TEAM_ID)).thenReturn(matchResults);

        when(statRepository.findShotZoneStatsByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findShotResultStatsByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByTeam(TEST_TEAM_ID))
                .thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByTeam(TEST_TEAM_ID))
                .thenReturn(List.of());
        when(statRepository.findFoulCountByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findTurnoversByTeam(TEST_TEAM_ID)).thenReturn(0);

        // 2. Exercise class under test
        TeamStatsDto result =
                statService.getTeamStats(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(0, result.getWins());
        assertEquals(0, result.getLosses());
        assertEquals(0, result.getDraws());
        assertEquals(0, result.getMatchesPlayed());
        assertEquals(0.0, result.getTurnoverPerMatch(), 0.01);
    }

    // ========== GET TEAM MEMBER STATS ==========

    @Test
    public void getTeamMemberStats_shouldThrowNotTeamMemberException_whenMemberNotFound() {
        // 1. Preconditions
        when(teamMemberService.getTeamMember(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.empty());

        // 2. Exercise class under test & 3. Assertions
        assertThrows(
                NotTeamMemberException.class,
                () ->
                        statService.getTeamMemberStats(
                                TEST_INSTITUTION_ID,
                                TEST_TEAM_ID,
                                TEST_MEMBER_ID,
                                TEST_REQUESTER_ID));

        verify(statRepository, never()).findShotZoneStatsByUser(anyLong());
    }

    @Test
    public void getTeamMemberStats_shouldReturnTeamMemberStats_whenMemberExists() {
        // 1. Preconditions
        when(teamMemberService.getTeamMember(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(new TeamMember()));

        List<ShotZoneStats> shotZoneStats = List.of(new ShotZoneStats(Zone.INTERIOR_CENTER, 3L, 2L));
        when(statRepository.findShotZoneStatsByUser(TEST_MEMBER_ID)).thenReturn(shotZoneStats);

        List<ShotResultStats> shotResultStats =
                List.of(new ShotResultStats(ShotResult.CENTER, 3L, 2L));
        when(statRepository.findShotResultStatsByUser(TEST_MEMBER_ID)).thenReturn(shotResultStats);

        List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
                List.of(new GoalkeeperSavesPerShotZone(Zone.INTERIOR_CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByUser(TEST_MEMBER_ID))
                .thenReturn(goalkeeperSavesPerShotZone);

        List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
                List.of(new GoalkeeperSavesPerShotResult(ShotResult.CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByUser(TEST_MEMBER_ID))
                .thenReturn(goalkeeperSavesPerShotResult);

        List<FoulCount> foulCount = List.of(new FoulCount(FoulType.FOUL, 5L));
        when(statRepository.findFoulCountByUser(TEST_MEMBER_ID)).thenReturn(foulCount);

        when(statRepository.findGoalsByUser(TEST_MEMBER_ID)).thenReturn(10);
        when(statRepository.findMatchesPlayedByUser(TEST_MEMBER_ID)).thenReturn(8);

        // 2. Exercise class under test
        TeamMemberStatsDto result =
                statService.getTeamMemberStats(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID, TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(10, result.getGoals());
        assertEquals(shotZoneStats, result.getShotZoneStats());
        assertEquals(shotResultStats, result.getShotResultStats());
        assertEquals(goalkeeperSavesPerShotZone, result.getGoalkeeperSavesPerShotZone());
        assertEquals(goalkeeperSavesPerShotResult, result.getGoalkeeperSavesPerShotResult());
        assertEquals(8, result.getMatchesPlayed());
        assertEquals(foulCount, result.getFoulCount());

        verify(statRepository).findShotZoneStatsByUser(TEST_MEMBER_ID);
        verify(statRepository).findShotResultStatsByUser(TEST_MEMBER_ID);
        verify(statRepository).findGoalkeeperSavesPercentagePerShotZoneByUser(TEST_MEMBER_ID);
        verify(statRepository).findGoalkeeperSavesPercentagePerShotResultByUser(TEST_MEMBER_ID);
        verify(statRepository).findFoulCountByUser(TEST_MEMBER_ID);
        verify(statRepository).findGoalsByUser(TEST_MEMBER_ID);
        verify(statRepository).findMatchesPlayedByUser(TEST_MEMBER_ID);
    }

    // ========== GET MATCH STATS ==========

    @Test
    public void getMatchStats_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        // 1. Preconditions
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.empty());

        // 2. Exercise class under test & 3. Assertions
        assertThrows(
                MatchNotFoundException.class,
                () ->
                        statService.getMatchStats(
                                TEST_INSTITUTION_ID,
                                TEST_TEAM_ID,
                                TEST_MATCH_ID,
                                TEST_REQUESTER_ID));

        verify(statRepository, never()).findShotZoneStatsByMatch(anyLong());
    }

    @Test
    public void getMatchStats_shouldReturnMatchStats_whenMatchExists() {
        // 1. Preconditions
        Match match = createTestMatch();
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(match));

        List<ShotZoneStats> shotZoneStats = List.of(new ShotZoneStats(Zone.INTERIOR_CENTER, 3L, 2L));
        when(statRepository.findShotZoneStatsByMatch(TEST_MATCH_ID)).thenReturn(shotZoneStats);

        List<ShotResultStats> shotResultStats =
                List.of(new ShotResultStats(ShotResult.CENTER, 3L, 2L));
        when(statRepository.findShotResultStatsByMatch(TEST_MATCH_ID)).thenReturn(shotResultStats);

        List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
                List.of(new GoalkeeperSavesPerShotZone(Zone.INTERIOR_CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatch(TEST_MATCH_ID))
                .thenReturn(goalkeeperSavesPerShotZone);

        List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
                List.of(new GoalkeeperSavesPerShotResult(ShotResult.CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByMatch(TEST_MATCH_ID))
                .thenReturn(goalkeeperSavesPerShotResult);

        List<FoulCount> foulCount = List.of(new FoulCount(FoulType.FOUL, 5L));
        when(statRepository.findFoulCountByMatch(TEST_MATCH_ID)).thenReturn(foulCount);

        List<TurnoverCount> turnoverCount = List.of(new TurnoverCount(TurnoverReason.BAD_PASS, 3L));
        when(statRepository.findTurnoverCountByMatch(TEST_MATCH_ID)).thenReturn(turnoverCount);

        MatchScore matchScore = new MatchScore(5, 3);
        when(statRepository.findMatchScore(TEST_MATCH_ID)).thenReturn(matchScore);

        // 2. Exercise class under test
        MatchStatsDto result =
                statService.getMatchStats(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(5, result.getHomeGoals());
        assertEquals(3, result.getAwayGoals());
        assertEquals(shotZoneStats, result.getShotZoneStats());
        assertEquals(shotResultStats, result.getShotResultStats());
        assertEquals(goalkeeperSavesPerShotZone, result.getGoalkeeperSavesPerShotZone());
        assertEquals(goalkeeperSavesPerShotResult, result.getGoalkeeperSavesPerShotResult());
        assertEquals(foulCount, result.getFoulCount());
        assertEquals(turnoverCount, result.getTurnovers());

        verify(statRepository).findShotZoneStatsByMatch(TEST_MATCH_ID);
        verify(statRepository).findShotResultStatsByMatch(TEST_MATCH_ID);
        verify(statRepository).findGoalkeeperSavesPercentagePerShotZoneByMatch(TEST_MATCH_ID);
        verify(statRepository).findGoalkeeperSavesPercentagePerShotResultByMatch(TEST_MATCH_ID);
        verify(statRepository).findFoulCountByMatch(TEST_MATCH_ID);
        verify(statRepository).findTurnoverCountByMatch(TEST_MATCH_ID);
        verify(statRepository).findMatchScore(TEST_MATCH_ID);
    }

    // ========== GET MATCH ASSIGNMENT STATS ==========

    @Test
    public void getMatchAssignmentStats_shouldThrowMatchNotFoundException_whenMatchNotFound() {
        // 1. Preconditions
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.empty());

        // 2. Exercise class under test & 3. Assertions
        assertThrows(
                MatchNotFoundException.class,
                () ->
                        statService.getMatchAssignmentStats(
                                TEST_INSTITUTION_ID,
                                TEST_TEAM_ID,
                                TEST_MATCH_ID,
                                TEST_PLAYER_ID,
                                TEST_REQUESTER_ID));

        verify(accessControlService, never()).isAssigned(anyLong(), anyLong());
    }

    @Test
    public void
            getMatchAssignmentStats_shouldThrowPlayerNotAssignedException_whenPlayerNotAssigned() {
        // 1. Preconditions
        Match match = createTestMatch();
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAssigned(TEST_PLAYER_ID, TEST_MATCH_ID)).thenReturn(false);

        // 2. Exercise class under test & 3. Assertions
        assertThrows(
                PlayerNotAssignedException.class,
                () ->
                        statService.getMatchAssignmentStats(
                                TEST_INSTITUTION_ID,
                                TEST_TEAM_ID,
                                TEST_MATCH_ID,
                                TEST_PLAYER_ID,
                                TEST_REQUESTER_ID));

        verify(statRepository, never()).findShotZoneStatsByMatchAndUser(anyLong(), anyLong());
    }

    @Test
    public void getMatchAssignmentStats_shouldReturnMatchAssignmentStats_whenPlayerAssigned() {
        // 1. Preconditions
        Match match = createTestMatch();
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAssigned(TEST_PLAYER_ID, TEST_MATCH_ID)).thenReturn(true);

        List<ShotZoneStats> shotZoneStats = List.of(new ShotZoneStats(Zone.INTERIOR_CENTER, 3L, 2L));
        when(statRepository.findShotZoneStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(shotZoneStats);

        List<ShotResultStats> shotResultStats =
                List.of(new ShotResultStats(ShotResult.CENTER, 3L, 2L));
        when(statRepository.findShotResultStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(shotResultStats);

        List<GoalkeeperSavesPerShotZone> goalkeeperSavesPerShotZone =
                List.of(new GoalkeeperSavesPerShotZone(Zone.INTERIOR_CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatchAndUser(
                        TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(goalkeeperSavesPerShotZone);

        List<GoalkeeperSavesPerShotResult> goalkeeperSavesPerShotResult =
                List.of(new GoalkeeperSavesPerShotResult(ShotResult.CENTER, 2L, 1L));
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByMatchAndUser(
                        TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(goalkeeperSavesPerShotResult);

        List<FoulCount> foulCount = List.of(new FoulCount(FoulType.FOUL, 5L));
        when(statRepository.findFoulCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(foulCount);

        List<TurnoverCount> turnoverCount = List.of(new TurnoverCount(TurnoverReason.BAD_PASS, 3L));
        when(statRepository.findTurnoverCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(turnoverCount);

        when(statRepository.findGoalsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(2);

        // 2. Exercise class under test
        MatchAssignmentStatsDto result =
                statService.getMatchAssignmentStats(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        TEST_PLAYER_ID,
                        TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(2, result.getGoals());
        assertEquals(shotZoneStats, result.getShotZoneGoalPercentage());
        assertEquals(shotResultStats, result.getShotResultGoalPercentage());
        assertEquals(goalkeeperSavesPerShotZone, result.getGoalkeeperSavesPerShotZone());
        assertEquals(goalkeeperSavesPerShotResult, result.getGoalkeeperSavesPerShotResult());
        assertEquals(foulCount, result.getFoulCount());
        assertEquals(turnoverCount, result.getTurnovers());

        verify(statRepository).findShotZoneStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID);
        verify(statRepository).findShotResultStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID);
        verify(statRepository)
                .findGoalkeeperSavesPercentagePerShotZoneByMatchAndUser(
                        TEST_MATCH_ID, TEST_PLAYER_ID);
        verify(statRepository)
                .findGoalkeeperSavesPercentagePerShotResultByMatchAndUser(
                        TEST_MATCH_ID, TEST_PLAYER_ID);
        verify(statRepository).findFoulCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID);
        verify(statRepository).findTurnoverCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID);
        verify(statRepository).findGoalsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID);
    }

    // ========== EDGE CASES ==========

    @Test
    public void getTeamMemberStats_shouldHandleEmptyStats_whenUserHasNoStats() {
        // 1. Preconditions
        when(teamMemberService.getTeamMember(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(new TeamMember()));

        when(statRepository.findShotZoneStatsByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findShotResultStatsByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByUser(TEST_MEMBER_ID))
                .thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByUser(TEST_MEMBER_ID))
                .thenReturn(List.of());
        when(statRepository.findFoulCountByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findGoalsByUser(TEST_MEMBER_ID)).thenReturn(0);
        when(statRepository.findMatchesPlayedByUser(TEST_MEMBER_ID)).thenReturn(0);

        // 2. Exercise class under test
        TeamMemberStatsDto result =
                statService.getTeamMemberStats(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID, TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(0, result.getGoals());
        assertTrue(result.getShotZoneStats().isEmpty());
        assertTrue(result.getShotResultStats().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotZone().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotResult().isEmpty());
        assertTrue(result.getFoulCount().isEmpty());
        assertEquals(0, result.getMatchesPlayed());
    }

    @Test
    public void getMatchStats_shouldHandleEmptyStats_whenMatchHasNoStats() {
        // 1. Preconditions
        Match match = createTestMatch();
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(match));

        when(statRepository.findShotZoneStatsByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findShotResultStatsByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatch(TEST_MATCH_ID))
                .thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByMatch(TEST_MATCH_ID))
                .thenReturn(List.of());
        when(statRepository.findFoulCountByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findTurnoverCountByMatch(TEST_MATCH_ID)).thenReturn(List.of());

        MatchScore matchScore = new MatchScore(0, 0);
        when(statRepository.findMatchScore(TEST_MATCH_ID)).thenReturn(matchScore);

        // 2. Exercise class under test
        MatchStatsDto result =
                statService.getMatchStats(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(0, result.getHomeGoals());
        assertEquals(0, result.getAwayGoals());
        assertTrue(result.getShotZoneStats().isEmpty());
        assertTrue(result.getShotResultStats().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotZone().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotResult().isEmpty());
        assertTrue(result.getFoulCount().isEmpty());
        assertTrue(result.getTurnovers().isEmpty());
    }

    @Test
    public void getMatchAssignmentStats_shouldHandleEmptyStats_whenPlayerHasNoStatsInMatch() {
        // 1. Preconditions
        Match match = createTestMatch();
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAssigned(TEST_PLAYER_ID, TEST_MATCH_ID)).thenReturn(true);

        when(statRepository.findShotZoneStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(List.of());
        when(statRepository.findShotResultStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatchAndUser(
                        TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByMatchAndUser(
                        TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(List.of());
        when(statRepository.findFoulCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(List.of());
        when(statRepository.findTurnoverCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID))
                .thenReturn(List.of());
        when(statRepository.findGoalsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(0);

        // 2. Exercise class under test
        MatchAssignmentStatsDto result =
                statService.getMatchAssignmentStats(
                        TEST_INSTITUTION_ID,
                        TEST_TEAM_ID,
                        TEST_MATCH_ID,
                        TEST_PLAYER_ID,
                        TEST_REQUESTER_ID);

        // 3. Assertions
        assertNotNull(result);
        assertEquals(0, result.getGoals());
        assertTrue(result.getShotZoneGoalPercentage().isEmpty());
        assertTrue(result.getShotResultGoalPercentage().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotZone().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotResult().isEmpty());
        assertTrue(result.getFoulCount().isEmpty());
        assertTrue(result.getTurnovers().isEmpty());
    }

    // ========== NULL HANDLING TESTS ==========

    @Test
    public void getTeamStats_shouldHandleNullRepositoryResponses_whenAllQueriesReturnNull() {
        // 1. Preconditions
        Team team = createTestTeam();
        when(teamService.getTeamById(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(team));

        // Mock all repository methods to return null or empty
        when(statRepository.findTeamMatchResults(TEST_TEAM_ID)).thenReturn(null);
        when(statRepository.findShotZoneStatsByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findShotResultStatsByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findFoulCountByTeam(TEST_TEAM_ID)).thenReturn(List.of());
        when(statRepository.findTurnoversByTeam(TEST_TEAM_ID)).thenReturn(null);

        // 2. Exercise class under test
        TeamStatsDto result = statService.getTeamStats(TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_REQUESTER_ID);

        // 3. Assertions - should not throw and return zeros
        assertNotNull(result);
        assertEquals(0, result.getWins());
        assertEquals(0, result.getLosses());
        assertEquals(0, result.getDraws());
        assertEquals(0, result.getMatchesPlayed());
        assertEquals(0.0, result.getTurnoverPerMatch(), 0.01);
        assertTrue(result.getShotZoneStats().isEmpty());
        assertTrue(result.getShotResultStats().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotZone().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotResult().isEmpty());
        assertTrue(result.getFoulCount().isEmpty());
    }

    @Test
    public void getTeamMemberStats_shouldHandleNullRepositoryResponses_whenAllQueriesReturnNull() {
        // 1. Preconditions
        when(teamMemberService.getTeamMember(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(new TeamMember()));

        // Mock all repository methods to return null or empty
        when(statRepository.findShotZoneStatsByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findShotResultStatsByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findFoulCountByUser(TEST_MEMBER_ID)).thenReturn(List.of());
        when(statRepository.findGoalsByUser(TEST_MEMBER_ID)).thenReturn(null);
        when(statRepository.findMatchesPlayedByUser(TEST_MEMBER_ID)).thenReturn(null);

        // 2. Exercise class under test
        TeamMemberStatsDto result = statService.getTeamMemberStats(
                TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MEMBER_ID, TEST_REQUESTER_ID);

        // 3. Assertions - should not throw and return zeros
        assertNotNull(result);
        assertEquals(0, result.getGoals());
        assertEquals(0, result.getMatchesPlayed());
        assertTrue(result.getShotZoneStats().isEmpty());
        assertTrue(result.getShotResultStats().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotZone().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotResult().isEmpty());
        assertTrue(result.getFoulCount().isEmpty());
    }

    @Test
    public void getMatchStats_shouldHandleNullRepositoryResponses_whenAllQueriesReturnNull() {
        // 1. Preconditions
        Match match = createTestMatch();
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(match));

        // Mock all repository methods to return null or empty
        when(statRepository.findShotZoneStatsByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findShotResultStatsByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findFoulCountByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findTurnoverCountByMatch(TEST_MATCH_ID)).thenReturn(List.of());
        when(statRepository.findMatchScore(TEST_MATCH_ID)).thenReturn(null);

        // 2. Exercise class under test
        MatchStatsDto result = statService.getMatchStats(
                TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID);

        // 3. Assertions - should not throw and return zeros
        assertNotNull(result);
        assertEquals(0, result.getHomeGoals());
        assertEquals(0, result.getAwayGoals());
        assertTrue(result.getShotZoneStats().isEmpty());
        assertTrue(result.getShotResultStats().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotZone().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotResult().isEmpty());
        assertTrue(result.getFoulCount().isEmpty());
        assertTrue(result.getTurnovers().isEmpty());
    }

    @Test
    public void getMatchAssignmentStats_shouldHandleNullRepositoryResponses_whenAllQueriesReturnNull() {
        // 1. Preconditions
        Match match = createTestMatch();
        when(matchService.getMatchById(
                        TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_REQUESTER_ID))
                .thenReturn(Optional.of(match));
        when(accessControlService.isAssigned(TEST_PLAYER_ID, TEST_MATCH_ID)).thenReturn(true);

        // Mock all repository methods to return null or empty
        when(statRepository.findShotZoneStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(List.of());
        when(statRepository.findShotResultStatsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotZoneByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(List.of());
        when(statRepository.findGoalkeeperSavesPercentagePerShotResultByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(List.of());
        when(statRepository.findFoulCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(List.of());
        when(statRepository.findTurnoverCountByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(List.of());
        when(statRepository.findGoalsByMatchAndUser(TEST_MATCH_ID, TEST_PLAYER_ID)).thenReturn(null);

        // 2. Exercise class under test
        MatchAssignmentStatsDto result = statService.getMatchAssignmentStats(
                TEST_INSTITUTION_ID, TEST_TEAM_ID, TEST_MATCH_ID, TEST_PLAYER_ID, TEST_REQUESTER_ID);

        // 3. Assertions - should not throw and return zeros
        assertNotNull(result);
        assertEquals(0, result.getGoals());
        assertTrue(result.getShotZoneGoalPercentage().isEmpty());
        assertTrue(result.getShotResultGoalPercentage().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotZone().isEmpty());
        assertTrue(result.getGoalkeeperSavesPerShotResult().isEmpty());
        assertTrue(result.getFoulCount().isEmpty());
        assertTrue(result.getTurnovers().isEmpty());
    }
}
