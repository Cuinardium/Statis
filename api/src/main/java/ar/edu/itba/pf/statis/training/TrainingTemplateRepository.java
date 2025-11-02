package ar.edu.itba.pf.statis.training;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingTemplateRepository extends JpaRepository<TrainingTemplate, Long> {

    /**
     * Checks if a conflicting training template exists for a given institution,
     * day, time, and any of the specified team IDs.
     */
    boolean existsByInstitutionIdAndDayAndTimeAndTeams_IdIn(
            Long institutionId,
            DayOfWeek day,
            LocalTime time,
            Collection<Long> teamIds);
}
