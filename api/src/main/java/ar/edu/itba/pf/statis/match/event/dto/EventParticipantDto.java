package ar.edu.itba.pf.statis.match.event.dto;

import ar.edu.itba.pf.statis.match.event.EventParticipant;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantRole;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantSide;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventParticipantDto {
    private Long id;
    private ParticipantRole role;
    private ParticipantSide side;
    private Long userId; // nullable, for OURS
    private Integer opponentShirtNumber; // nullable, for OPPONENT

    public static EventParticipantDto fromEntity(EventParticipant ep) {
        return new EventParticipantDto(
            ep.getId(),
            ep.getRole(),
            ep.getSide(),
            ep.getUser() != null ? ep.getUser().getId() : null,
            ep.getOpponentShirtNumber()
        );
    }
}
