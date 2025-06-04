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

    // Métodos de utilidad para manejar las relaciones

    /**
     * Agrega un nuevo miembro con el rol indicado. Lanza AlreadyInInstitutionException
     * si el usuario ya
     * estaba agregado.
     * @throws AlreadyInInstitutionException 
     */
    public void addMember(User user, InstitutionRole role) throws AlreadyInInstitutionException {
        // 1. Verificar que el usuario no esté ya en la colección
        boolean exist = members.stream().anyMatch(m -> m.getUser().getId().equals(user.getId()));
        if (exist) {
            throw new AlreadyInInstitutionException(user.getId(), id);
        }

        // 2. Crear el ID compuesto
        InstitutionMemberId id = new InstitutionMemberId();
        id.setInstitutionId(this.id);
        id.setUserId(user.getId());

        // 3. Construir el objeto puente
        InstitutionMember member = new InstitutionMember();
        member.setId(id);
        member.setInstitution(this); // vincular bidireccional
        member.setUser(user);
        member.setRole(role);

        // 4. Añadir a la colección
        this.members.add(member);
    }

    /** Remueve un miembro por su usuario. */
    public void removeMember(User user) {
        members.removeIf(m -> m.getUser().getId().equals(user.getId()));
    }
}
