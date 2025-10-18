package ar.edu.itba.pf.statis.stat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamMatchResultCount {
    private Long wins;
    private Long losses;
    private Long draws;
    private Long matchesPlayed;
}
