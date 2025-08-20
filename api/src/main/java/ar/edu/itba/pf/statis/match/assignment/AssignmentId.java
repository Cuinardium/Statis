package ar.edu.itba.pf.statis.match.assignment;

import jakarta.persistence.Embeddable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class AssignmentId implements Serializable {
    private Long matchId;
    private Long userId;
}