

package ar.edu.itba.pf.statis.training.absence;

import ar.edu.itba.pf.statis.training.Training;
import ar.edu.itba.pf.statis.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "training_absences")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class TrainingAbsence {

    @EmbeddedId
    private TrainingAbsenceId id = new TrainingAbsenceId();

    @MapsId("trainingId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Training training;

    @MapsId("userId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    @Column(nullable = false, length = 1000)
    private String reason;
}
