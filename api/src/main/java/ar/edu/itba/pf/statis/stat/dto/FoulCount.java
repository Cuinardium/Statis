package ar.edu.itba.pf.statis.stat.dto;

import ar.edu.itba.pf.statis.match.event.enums.FoulType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FoulCount {
    private FoulType foulType;
    private Long count;
}
