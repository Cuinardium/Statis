package ar.edu.itba.pf.statis.match.event.dto;

import ar.edu.itba.pf.statis.match.event.dto.validation.ValidEventParticipantRequest;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantRole;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantSide;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidEventParticipantRequest
public class CreateEventParticipantRequest {
    @NotNull
    private ParticipantRole role;

    @NotNull
    private ParticipantSide side;

    private Long userId; // nullable, for OURS
    private Integer opponentShirtNumber; // nullable, for OPPONENT
}
