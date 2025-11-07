
package ar.edu.itba.pf.statis.training.absence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingAbsenceRepository extends JpaRepository<TrainingAbsence, TrainingAbsenceId> {

    List<TrainingAbsence> findById_TrainingId(Long trainingId);
}
