package ar.edu.itba.pf.statis.institution.membership;

import jakarta.persistence.Embeddable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class InstitutionMemberId implements Serializable {
    private Long institutionId;
    private Long userId;
}
