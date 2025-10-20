package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.match.event.Event;
import ar.edu.itba.pf.statis.stat.dto.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StatRepository extends JpaRepository<Event, Long> {

/*
 * SHOT ZONE STATS (goals, misses)
 */

@Query(
    """
          SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneStats(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
          )
          FROM Event e
          JOIN e.participants p
          WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotZone IS NOT NULL
            AND e.match.team.id = :teamId
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
          GROUP BY e.shotZone
          """)
List<ShotZoneStats> findShotZoneStatsByTeam(@Param("teamId") Long teamId);

@Query(
    """
          SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneStats(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
          )
          FROM Event e
          JOIN e.participants p
          WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotZone IS NOT NULL
            AND p.user.id = :userId
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
          GROUP BY e.shotZone
          """)
List<ShotZoneStats> findShotZoneStatsByUser(@Param("userId") Long userId);

@Query(
    """
          SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneStats(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
          )
          FROM Event e
          JOIN e.participants p
          WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotZone IS NOT NULL
            AND e.match.id = :matchId
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
          GROUP BY e.shotZone
          """)
List<ShotZoneStats> findShotZoneStatsByMatch(@Param("matchId") Long matchId);

@Query(
    """
          SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneStats(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
          )
          FROM Event e
          JOIN e.participants p
          WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotZone IS NOT NULL
            AND e.match.id = :matchId
            AND p.user.id = :userId
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
          GROUP BY e.shotZone
          """)
List<ShotZoneStats> findShotZoneStatsByMatchAndUser(
    @Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * SHOT RESULT stats (goals, misses)
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultStats(
                e.shotResult,
                SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
                SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
                AND e.shotResult IS NOT NULL
                AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
                AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
                AND e.match.team.id = :teamId
            GROUP BY e.shotResult
            """)
  List<ShotResultStats> findShotResultStatsByTeam(
      @Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultStats(
                e.shotResult,
                SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
                SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
                AND e.shotResult IS NOT NULL
                AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
                AND p.user.id = :userId
            GROUP BY e.shotResult
            """)
  List<ShotResultStats> findShotResultStatsByUser(
      @Param("userId") Long userId);

  @Query(
      """
          SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultStats(
            e.shotResult,
            SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
            SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
          )
          FROM Event e
          JOIN e.participants p
          WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.match.id = :matchId
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
          GROUP BY e.shotResult""")
  List<ShotResultStats> findShotResultStatsByMatch(
      @Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultStats(
              e.shotResult,
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
              AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
              AND e.match.id = :matchId
              AND p.user.id = :userId
              AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            GROUP BY e.shotResult
            """)
  List<ShotResultStats> findShotResultStatsByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * GOALKEEPER SAVES PER SHOT ZONE (saves, allowed)
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
            AND e.match.team.id = :teamId
            GROUP BY e.shotZone
            """)
  List<GoalkeeperSavesPerShotZone> findGoalkeeperSavesPercentagePerShotZoneByTeam(
      @Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND p.user.id = :userId
            GROUP BY e.shotZone
            """)
  List<GoalkeeperSavesPerShotZone> findGoalkeeperSavesPercentagePerShotZoneByUser(
      @Param("userId") Long userId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
            AND e.match.id = :matchId
            GROUP BY e.shotZone
            """)
  List<GoalkeeperSavesPerShotZone> findGoalkeeperSavesPercentagePerShotZoneByMatch(
      @Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(
              e.shotZone,
              SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
              SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND e.match.id = :matchId
            AND p.user.id = :userId
            GROUP BY e.shotZone
            """)
  List<GoalkeeperSavesPerShotZone> findGoalkeeperSavesPercentagePerShotZoneByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * GOALKEEPER SAVES PERCENTAGE PER SHOT RESULT (saves, allowed)
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(
                e.shotResult,
                SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
                SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
            AND e.match.team.id = :teamId
            GROUP BY e.shotResult
            """)
  List<GoalkeeperSavesPerShotResult> findGoalkeeperSavesPercentagePerShotResultByTeam(
      @Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(
                e.shotResult,
                SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
                SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND p.user.id = :userId
            GROUP BY e.shotResult
            """)
  List<GoalkeeperSavesPerShotResult> findGoalkeeperSavesPercentagePerShotResultByUser(
      @Param("userId") Long userId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(
                e.shotResult,
                SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
                SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
            AND e.match.id = :matchId
            GROUP BY e.shotResult
            """)
  List<GoalkeeperSavesPerShotResult> findGoalkeeperSavesPercentagePerShotResultByMatch(
      @Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(
                e.shotResult,
                SUM(CASE WHEN e.shotConverted = false THEN 1 ELSE 0 END),
                SUM(CASE WHEN e.shotConverted = true THEN 1 ELSE 0 END)
            )
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND e.match.id = :matchId
            AND p.user.id = :userId
            GROUP BY e.shotResult
            """)
  List<GoalkeeperSavesPerShotResult> findGoalkeeperSavesPercentagePerShotResultByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * FOUL COUNT
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.FoulCount(e.foulType, COUNT(e))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL
                AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
                AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
                AND e.match.team.id = :teamId
            GROUP BY e.foulType
            """)
  List<FoulCount> findFoulCountByTeam(@Param("teamId") Long teamId);

  @Query(
      """
              SELECT new ar.edu.itba.pf.statis.stat.dto.FoulCount(e.foulType, COUNT(e))
              FROM Event e
              JOIN e.participants p
              WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL
               AND p.user.id = :userId
               AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
              GROUP BY e.foulType
              """)
  List<FoulCount> findFoulCountByUser(@Param("userId") Long userId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.FoulCount(e.foulType, COUNT(e))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL
                AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
                AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
                AND e.match.id = :matchId
            GROUP BY e.foulType
            """)
  List<FoulCount> findFoulCountByMatch(@Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.FoulCount(e.foulType, COUNT(e))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL
             AND e.match.id = :matchId
             AND p.user.id = :userId
             AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            GROUP BY e.foulType
            """)
  List<FoulCount> findFoulCountByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * TURNOVER COUNT
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.TurnoverCount(e.turnoverReason, COUNT(e))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.TURNOVER
               AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
               AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
               AND e.match.id = :matchId
            GROUP BY e.turnoverReason
            """)
  List<TurnoverCount> findTurnoverCountByMatch(@Param("matchId") Long matchId);

  @Query(
      """
              SELECT new ar.edu.itba.pf.statis.stat.dto.TurnoverCount(e.turnoverReason, COUNT(e))
              FROM Event e
              JOIN e.participants p
              WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.TURNOVER
               AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
               AND e.match.id = :matchId
               AND p.user.id = :userId
              GROUP BY e.turnoverReason
              """)
  List<TurnoverCount> findTurnoverCountByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);

  @Query(
      """
        SELECT COALESCE(COUNT(e), 0)
        FROM Event e
        JOIN e.participants p
        WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.TURNOVER
            AND p.side = ar.edu.itba.pf.statis.match.event.enums.Side.OURS
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            AND e.match.team.id = :teamId
    """)
  Integer findTurnoversByTeam(@Param("teamId") Long teamId);

  /*
   * TEAM MATCH RESULTS
   */
  @Query(
      nativeQuery = true,
      value =
          """
      WITH MatchScores AS (
          SELECT
              e.match_id,
              SUM(CASE WHEN p.side = 'OURS' THEN 1 ELSE 0 END) as team_score,
              SUM(CASE WHEN p.side = 'OPPONENT' THEN 1 ELSE 0 END) as opponent_score
          FROM match_events e
          JOIN event_participants p ON e.id = p.event_id
          JOIN matches m ON e.match_id = m.id
          WHERE e.kind = 'SHOT'
            AND e.shot_converted = true
            AND p.role = 'PRIMARY'
            AND m.team_id = :teamId
          GROUP BY e.match_id, m.team_id
      )
      SELECT
          CAST(SUM(CASE WHEN team_score > opponent_score THEN 1 ELSE 0 END) as BIGINT) as wins,
          CAST(SUM(CASE WHEN team_score < opponent_score THEN 1 ELSE 0 END) as BIGINT) as losses,
          CAST(SUM(CASE WHEN team_score = opponent_score THEN 1 ELSE 0 END) as BIGINT) as draws,
          CAST(COUNT(*) as BIGINT) as matchesPlayed
      FROM MatchScores
    """)
  TeamMatchResultCount findTeamMatchResults(@Param("teamId") Long teamId);

  /*
   * GOALS
   */

  @Query(
      """
        SELECT COALESCE(COUNT(e), 0)
        FROM Event e
        JOIN e.participants p
        WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
        AND e.shotConverted = true
        AND p.user.id = :userId
        AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
    """)
  Integer findGoalsByUser(@Param("userId") Long userId);

  @Query(
      """
        SELECT COALESCE(COUNT(e), 0)
        FROM Event e
        JOIN e.participants p
        WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
        AND e.shotConverted = true
        AND p.user.id = :userId
        AND e.match.id = :matchId
        AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
    """)
  Integer findGoalsByMatchAndUser(@Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * MATCHES PLAYED
   */

  @Query(
      """
        SELECT COALESCE(COUNT(DISTINCT e.match.id), 0)
        FROM Event e
        JOIN e.participants p
        WHERE p.user.id = :userId
    """)
  Integer findMatchesPlayedByUser(@Param("userId") Long userId);

  /*
   * MATCH SCORE
   */

  @Query(
      nativeQuery = true,
      value =
          """
                  SELECT
                      CAST(COALESCE(SUM(CASE WHEN p.side = 'OURS' THEN 1 ELSE 0 END), 0) as INTEGER) as homeGoals,
                      CAST(COALESCE(SUM(CASE WHEN p.side = 'OPPONENT' THEN 1 ELSE 0 END), 0) as INTEGER) as awayGoals
                  FROM match_events e
                  JOIN event_participants p ON e.id = p.event_id
                  WHERE e.kind = 'SHOT'
                    AND e.shot_converted = true
                    AND e.match_id = :matchId
                    AND p.role = 'PRIMARY'
                  """)
  MatchScore findMatchScore(@Param("matchId") Long matchId);
}
