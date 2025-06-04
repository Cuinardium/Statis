package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.user.User;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "institution_members", uniqueConstraints = @UniqueConstraint(columnNames = "user_id"))
@Getter
@Setter
@NoArgsConstructor
public class InstitutionMember {

    @EmbeddedId
    private InstitutionMemberId id = new InstitutionMemberId();

    /* --- Relaciones --- */
    @MapsId("institutionId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Institution institution;

    @MapsId("userId")
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    /* --- Atributos del vínculo --- */
    @Enumerated(EnumType.STRING)
    private InstitutionRole role; // ADMIN | MEMBER
}
