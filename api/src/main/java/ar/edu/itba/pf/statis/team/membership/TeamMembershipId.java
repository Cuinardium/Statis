package ar.edu.itba.pf.statis.team.membership;

import jakarta.persistence.Embeddable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class TeamMembershipId implements Serializable {
    private Long teamId;
    private Long userId;
}
