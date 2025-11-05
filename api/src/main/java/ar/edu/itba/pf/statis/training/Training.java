package ar.edu.itba.pf.statis.training;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import ar.edu.itba.pf.statis.training.absence.TrainingAbsence;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "trainings")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private TrainingTemplate trainingTemplate;

    @OneToMany(mappedBy = "training", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TrainingAbsence> absences = new HashSet<>();

    public void addAbsence(TrainingAbsence absence) {
        this.getAbsences().add(absence);
        absence.setTraining(this);
    }

    public void removeAbsence(TrainingAbsence absence) {
        this.getAbsences().remove(absence);
        absence.setTraining(null);
    }
}
