package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.team.membership.TeamMember;
import ar.edu.itba.pf.statis.training.TrainingTemplate;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "teams")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class Team {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    /* --- Relaciones --- */

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Institution institution;

    // Miembros del equipo con datos adicionales
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TeamMember> members = new HashSet<>();

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Match> matches = new HashSet<>();

    // TODO:: planiilla default

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "team_training_templates", joinColumns = @JoinColumn(name = "team_id"), inverseJoinColumns = @JoinColumn(name = "training_template_id"))
    private Set<TrainingTemplate> trainingTemplates = new HashSet<>();

    public Team(String name, Institution institution) {
        this.name = name;
        this.institution = institution;
    }


    public void addTrainingTemplate(TrainingTemplate template) {
        this.trainingTemplates.add(template);
        template.getTeams().add(this);
    }

    public void removeTrainingTemplate(TrainingTemplate template) {
        this.trainingTemplates.remove(template);
        template.getTeams().remove(this);
    }
}
