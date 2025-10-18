package ar.edu.itba.pf.statis.stat.dto;

import ar.edu.itba.pf.statis.match.event.enums.TurnoverReason;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TurnoverCount {
    private TurnoverReason reason;
    private Long count;
}