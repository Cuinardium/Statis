package ar.edu.itba.pf.statis.training;

import ar.edu.itba.pf.statis.team.Team;

import jakarta.persistence.criteria.Join;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Set;

public class TrainingSpecifications {

    /** Private constructor to prevent instantiation. */
    private TrainingSpecifications() {
    }

    /** Finds trainings that occur AFTER the given date. */
    public static Specification<Training> isFutureTraining(LocalDate currentDate) {
        return (root, _, cb) -> cb.greaterThanOrEqualTo(root.get("date"), currentDate);
    }

    /**
     * Finds trainings belonging to a specific Institution. This requires joining
     * through
     * TrainingTemplate.
     */
    public static Specification<Training> byInstitution(Long institutionId) {
        return (root, _, cb) -> {
            Join<Training, TrainingTemplate> template = root.join("trainingTemplate");
            return cb.equal(template.get("institution").get("id"), institutionId);
        };
    }

    /**
     * Finds trainings where the associated template is linked to ANY of the
     * provided team IDs.
     */
    public static Specification<Training> byTeamIds(Set<Long> teamIds) {
        return (root, query, _) -> {
            // Ensure distinct results, as a training might match multiple teams
            query.distinct(true);

            // Join Training -> TrainingTemplate -> Team
            Join<Training, TrainingTemplate> template = root.join("trainingTemplate");
            Join<TrainingTemplate, Team> teams = template.join("teams");

            // Check if the team's ID is in the provided set
            return teams.get("id").in(teamIds);
        };
    }
}
