package ar.edu.itba.pf.statis.training.absence;

import java.io.Serializable;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class TrainingAbsenceId implements Serializable {
    private Long trainingId;
    private Long userId;
}
