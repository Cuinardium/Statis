package ar.edu.itba.pf.statis.training.dto;

import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * TrainingQuery Used for filtering trainings in queries (e.g., by team IDs).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainingQuery {

    /** Filter trainings by team IDs (optional) */
    private Set<@Positive(message = "Team ID must be positive") Long> teamIds;
}
