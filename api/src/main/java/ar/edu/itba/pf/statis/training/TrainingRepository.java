package ar.edu.itba.pf.statis.training;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TrainingRepository
        extends JpaRepository<Training, Long>, JpaSpecificationExecutor<Training> {
    /**
     * Checks if a Training record already exists for a specific template on a
     * specific date.
     */
    boolean existsByTrainingTemplateAndDate(TrainingTemplate trainingTemplate, LocalDate date);
}
