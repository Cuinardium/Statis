package ar.edu.itba.pf.statis.stat.dto;

import ar.edu.itba.pf.statis.match.event.enums.Zone;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GoalkeeperSavesPerShotZone {
    private Zone shotZone;
    private Long saves;
    private Long goalsAllowed;
}
