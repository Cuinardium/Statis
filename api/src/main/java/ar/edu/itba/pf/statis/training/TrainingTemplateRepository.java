package ar.edu.itba.pf.statis.training;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface TrainingTemplateRepository extends JpaRepository<TrainingTemplate, Long> {

    /**
     * Checks if a conflicting training template exists for a given institution,
     * day, time, and any
     * of the specified team IDs.
     */
    boolean existsByInstitutionIdAndDayAndTimeAndTeams_IdIn(
            Long institutionId, DayOfWeek day, LocalTime time, Collection<Long> teamIds);

    /** Finds all training templates for a given institution. */
    @EntityGraph(attributePaths = { "teams" })
    List<TrainingTemplate> findByInstitutionId(Long institutionId);

    /** Finds all training templates for a given day of the week. */
    @EntityGraph(attributePaths = { "teams" })
    List<TrainingTemplate> findByDay(DayOfWeek day);

    @Query("SELECT t FROM TrainingTemplate t LEFT JOIN FETCH t.teams")
    @EntityGraph(attributePaths = { "teams" })
    List<TrainingTemplate> findAllWithTeams();

    @EntityGraph(attributePaths = { "teams" })
    List<TrainingTemplate> findByTeams_Id(Long teamId);
}
