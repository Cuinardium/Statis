
package ar.edu.itba.pf.statis.training.absence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrainingAbsenceRepository extends JpaRepository<TrainingAbsence, TrainingAbsenceId> {

    List<TrainingAbsence> findById_TrainingId(Long trainingId);

    /**
     * Finds all training absences for a specific user in trainings that involve a specific team.
     * This query joins through Training -> TrainingTemplate -> Teams to find absences
     * where the training template includes the specified team.
     *
     * @param userId The ID of the user
     * @param teamId The ID of the team
     * @return List of training absences for the user in trainings involving the team
     */
    @Query("SELECT ta FROM TrainingAbsence ta " +
           "JOIN ta.training t " +
           "JOIN t.trainingTemplate tt " +
           "JOIN tt.teams team " +
           "WHERE ta.user.id = :userId " +
           "AND team.id = :teamId")
    List<TrainingAbsence> findByUserIdAndTrainingTemplateTeamsId(@Param("userId") Long userId, @Param("teamId") Long teamId);
}
