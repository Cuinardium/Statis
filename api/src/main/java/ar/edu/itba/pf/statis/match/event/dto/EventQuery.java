package ar.edu.itba.pf.statis.match.event.dto;

import ar.edu.itba.pf.statis.match.event.enums.EventKind;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventQuery {
    private EventKind kind;
}
