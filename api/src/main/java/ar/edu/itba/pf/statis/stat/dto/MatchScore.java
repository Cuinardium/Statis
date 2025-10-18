package ar.edu.itba.pf.statis.stat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MatchScore {
    private Integer homeGoals;
    private Integer awayGoals;
}
