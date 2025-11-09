package ar.edu.itba.pf.statis.match.event.dto;

import ar.edu.itba.pf.statis.common.dto.OptimisticDto;
import ar.edu.itba.pf.statis.match.event.dto.validation.ValidCreateEventRequest;
import ar.edu.itba.pf.statis.match.event.enums.*;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ValidCreateEventRequest
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
public class CreateEventRequest extends OptimisticDto {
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
