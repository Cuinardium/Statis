package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.user.User;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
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

    @MapsId("matchId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Match match;

    @MapsId("userId")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User user;

    public Assignment(Match match, User user) {
        this.match = match;
        this.user = user;
        this.id.setMatchId(match.getId());
        this.id.setUserId(user.getId());
    }
}