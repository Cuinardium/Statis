package ar.edu.itba.pf.statis.match.event.dto;

import ar.edu.itba.pf.statis.match.event.dto.validation.ValidCreateEventRequest;
import ar.edu.itba.pf.statis.match.event.enums.*;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidCreateEventRequest
@Builder
public class CreateEventRequest {
    @NotNull
    private EventKind kind;

    @NotNull
    private Integer clockSeconds;

    private ShotResult shotResult;
    private Zone shotZone;
    private Boolean shotConverted;
    private Boolean actionSuccessful;
    private Sanction sanction;
    private FoulType foulType;
    private TurnoverReason turnoverReason;
    private Side side;
    private Set<CreateEventParticipantRequest> participants;
}
