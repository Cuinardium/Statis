package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.stat.dto.FoulCount;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult;
import ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone;
import ar.edu.itba.pf.statis.stat.dto.ShotResultGoalPercentage;
import ar.edu.itba.pf.statis.stat.dto.ShotZoneGoalPercentage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StatRepository
    extends JpaRepository<ar.edu.itba.pf.statis.match.event.Event, Long> {

  /*
   * GOAL PERCENTAGE PER SHOT ZONE
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneGoalPercentage(e.shotZone, AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END))
            FROM Event e
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT AND e.shotZone IS NOT NULL AND e.match.team.id = :teamId
            GROUP BY e.shotZone
            """)
  List<ShotZoneGoalPercentage> findGoalPercentagePerShotZoneByTeam(@Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneGoalPercentage(e.shotZone, AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT AND e.shotZone IS NOT NULL AND p.user.id = :userId
            GROUP BY e.shotZone
            """)
  List<ShotZoneGoalPercentage> findGoalPercentagePerShotZoneByUser(@Param("userId") Long userId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneGoalPercentage(e.shotZone, AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
              AND e.shotZone IS NOT NULL
              AND e.match.id = :matchId
              AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
              AND p.user IN (SELECT tm.user FROM TeamMember tm WHERE tm.team = e.match.team)
            GROUP BY e.shotZone
            """)
  List<ShotZoneGoalPercentage> findGoalPercentagePerShotZoneByMatch(@Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotZoneGoalPercentage(e.shotZone, AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT AND e.shotZone IS NOT NULL AND e.match.id = :matchId AND p.user.id = :userId
            GROUP BY e.shotZone
            """)
  List<ShotZoneGoalPercentage> findGoalPercentagePerShotZoneByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * GOAL PERCENTAGE PER SHOT RESULT
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultGoalPercentage(e.shotResult, AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END))
            FROM Event e
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE) AND e.match.team.id = :teamId
            GROUP BY e.shotResult
            """)
  List<ShotResultGoalPercentage> findGoalPercentagePerShotResultByTeam(
      @Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultGoalPercentage(e.shotResult, AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE) AND p.user.id = :userId
            GROUP BY e.shotResult
            """)
  List<ShotResultGoalPercentage> findGoalPercentagePerShotResultByUser(
      @Param("userId") Long userId);

  @Query(
      """
                          SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultGoalPercentage(e.shotResult, AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END))
                          FROM Event e
                          JOIN e.participants p
                          WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
                            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
                            AND e.match.id = :matchId
                            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
                            AND p.user IN (SELECT tm.user FROM TeamMember tm WHERE tm.team = e.match.team)
                          GROUP BY e.shotResult""")
  List<ShotResultGoalPercentage> findGoalPercentagePerShotResultByMatch(
      @Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.ShotResultGoalPercentage(
                e.shotResult,
                 AVG(CASE WHEN e.shotConverted = true THEN 100.0 ELSE 0.0 END)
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
  List<ShotResultGoalPercentage> findGoalPercentagePerShotResultByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);

  /*
   * GOALKEEPER SAVES PERCENTAGE PER SHOT ZONE
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(e.shotZone, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND e.match.team.id = :teamId
            GROUP BY e.shotZone
            """)
  List<GoalkeeperSavesPerShotZone> findGoalkeeperSavesPercentagePerShotZoneByTeam(
      @Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(e.shotZone, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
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
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(e.shotZone, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND e.match.id = :matchId
            AND p.user IN (SELECT tm.user FROM TeamMember tm WHERE tm.team = e.match.team)
            GROUP BY e.shotZone
            """)
  List<GoalkeeperSavesPerShotZone> findGoalkeeperSavesPercentagePerShotZoneByMatch(
      @Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotZone(e.shotZone, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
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
   * GOALKEEPER SAVES PERCENTAGE PER SHOT RESULT
   */

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(e.shotResult, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND e.match.team.id = :teamId
            GROUP BY e.shotResult
            """)
  List<GoalkeeperSavesPerShotResult> findGoalkeeperSavesPercentagePerShotResultByTeam(
      @Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(e.shotResult, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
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
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(e.shotResult, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.SHOT
            AND e.shotResult NOT IN (ar.edu.itba.pf.statis.match.event.enums.ShotResult.CLANK, ar.edu.itba.pf.statis.match.event.enums.ShotResult.OUTSIDE)
            AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.SECONDARY
            AND e.match.id = :matchId
            AND p.user IN (SELECT tm.user FROM TeamMember tm WHERE tm.team = e.match.team)
            GROUP BY e.shotResult
            """)
  List<GoalkeeperSavesPerShotResult> findGoalkeeperSavesPercentagePerShotResultByMatch(
      @Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.GoalkeeperSavesPerShotResult(e.shotResult, AVG(CASE WHEN e.shotConverted = false THEN 100.0 ELSE 0.0 END))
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
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL AND e.match.team.id = :teamId
            GROUP BY e.foulType
            """)
  List<FoulCount> findFoulCountByTeam(@Param("teamId") Long teamId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.FoulCount(e.foulType, COUNT(e))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL AND p.user.id = :userId AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            GROUP BY e.foulType
            """)
  List<FoulCount> findFoulCountByUser(@Param("userId") Long userId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.FoulCount(e.foulType, COUNT(e))
            FROM Event e
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL AND e.match.id = :matchId
            GROUP BY e.foulType
            """)
  List<FoulCount> findFoulCountByMatch(@Param("matchId") Long matchId);

  @Query(
      """
            SELECT new ar.edu.itba.pf.statis.stat.dto.FoulCount(e.foulType, COUNT(e))
            FROM Event e
            JOIN e.participants p
            WHERE e.kind = ar.edu.itba.pf.statis.match.event.enums.EventKind.FOUL AND e.match.id = :matchId AND p.user.id = :userId AND p.role = ar.edu.itba.pf.statis.match.event.enums.ParticipantRole.PRIMARY
            GROUP BY e.foulType
            """)
  List<FoulCount> findFoulCountByMatchAndUser(
      @Param("matchId") Long matchId, @Param("userId") Long userId);
}
