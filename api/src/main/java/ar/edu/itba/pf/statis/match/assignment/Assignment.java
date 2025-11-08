package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import ar.edu.itba.pf.statis.user.User;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "match_players")
@Getter
@Setter
@NoArgsConstructor
public class Assignment {

    @EmbeddedId
    private AssignmentId id = new AssignmentId();

    /* --- Team member data at time of creation --- */
    private Integer shirtNumber;
    @Enumerated(EnumType.STRING)
    private TeamRole teamRole;

    @MapsId("matchId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Match match;

    @MapsId("userId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;
}
