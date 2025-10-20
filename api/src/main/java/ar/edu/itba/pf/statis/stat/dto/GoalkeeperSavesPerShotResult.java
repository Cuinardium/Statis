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
public class GoalkeeperSavesPerShotResult {
    private ShotResult shotResult;
    private Long saves;
    private Long goalsAllowed;
}
