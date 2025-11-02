package ar.edu.itba.pf.statis.training;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.team.Team;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "training_templates")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class TrainingTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalTime time;

    @Column(nullable = false)
    private DayOfWeek day;

    @ManyToMany(mappedBy = "trainingTemplates")
    private Set<Team> teams = new HashSet<>();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Institution institution;


    public void addTeam(Team team) {
        this.getTeams().add(team);
        team.getTrainingTemplates().add(this);
    }
}
