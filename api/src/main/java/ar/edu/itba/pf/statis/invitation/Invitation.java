package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.user.User;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "invitations", uniqueConstraints = @UniqueConstraint(columnNames = { "institution_id",
        "invited_user_id" }))
@Getter
@Setter
@NoArgsConstructor
public class Invitation {

    @Id
    @GeneratedValue
    private Long id;

    /* --- Relaciones --- */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Institution institution;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "invited_user_id")
    private User invitedUser;

    /* --- Estado --- */
    @Enumerated(EnumType.STRING)
    private InvitationStatus status; // PENDING | ACCEPTED | DECLINED
    
    public Invitation(User invitedUser, Institution institution, InvitationStatus status) {
        this.invitedUser = invitedUser;
        this.institution = institution;
        this.status = status;
    }
}
