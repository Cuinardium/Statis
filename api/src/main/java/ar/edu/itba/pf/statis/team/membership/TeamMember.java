package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.user.User;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "team_members", uniqueConstraints = @UniqueConstraint(columnNames = { "team_id", "user_id" }))
@Getter
@Setter
@NoArgsConstructor
public class TeamMember {

    @EmbeddedId
    private TeamMemberId id = new TeamMemberId();

    /* --- Relaciones --- */
    @MapsId("teamId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Team team;

    @MapsId("userId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    /* --- Atributos del vínculo --- */
    private Integer shirtNumber; // Ejemplo de dato adicional

    @Enumerated(EnumType.STRING)
    private TeamRole teamRole;
}
