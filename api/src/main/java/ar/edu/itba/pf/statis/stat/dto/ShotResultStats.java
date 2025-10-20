package ar.edu.itba.pf.statis.stat.dto;

import ar.edu.itba.pf.statis.match.event.enums.ShotResult;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShotResultStats {
    private ShotResult shotResult;
    private Long goals;
    private Long misses;
}
