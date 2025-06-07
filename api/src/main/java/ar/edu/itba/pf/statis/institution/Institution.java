package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMember;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberId;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.invitation.Invitation;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.user.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "institutions")
@Getter
@Setter
@NoArgsConstructor
public class Institution {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    /* --- Relaciones --- */

    // Miembros (con rol dentro de la institución)
    @OneToMany(mappedBy = "institution", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<InstitutionMember> members = new HashSet<>();

    // Equipos que pertenecen a la institución
    @OneToMany(mappedBy = "institution", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Team> teams = new HashSet<>();

    // Invitaciones emitidas por la institución
    @OneToMany(mappedBy = "institution", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Invitation> invitations = new HashSet<>();

    public Institution(String name) {
        this.name = name;
    }
}
