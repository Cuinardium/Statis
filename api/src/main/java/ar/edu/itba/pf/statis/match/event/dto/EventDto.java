package ar.edu.itba.pf.statis.match.event.dto;

import ar.edu.itba.pf.statis.match.event.Event;
import ar.edu.itba.pf.statis.match.event.enums.EventKind;
import ar.edu.itba.pf.statis.match.event.enums.FoulType;
import ar.edu.itba.pf.statis.match.event.enums.Sanction;
import ar.edu.itba.pf.statis.match.event.enums.ShotResult;
import ar.edu.itba.pf.statis.match.event.enums.TurnoverReason;
import ar.edu.itba.pf.statis.match.event.enums.Zone;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventDto {
    private Long id;
    private EventKind kind;
    private Integer clockSeconds;
    private ShotResult shotResult;
    private Zone shotZone;
    private Boolean shotConverted;
    private Boolean actionSuccessful;
    private Sanction sanction;
    private FoulType foulType;
    private TurnoverReason turnoverReason;
    private Set<EventParticipantDto> participants;
    private URI url;

    public static EventDto fromEntity(Event event) {
        if (event == null) {
            return null;
        }
        EventDto dto = new EventDto();

        dto.setId(event.getId());
        dto.setKind(event.getKind());
        dto.setClockSeconds(event.getClockSeconds());

        dto.setShotResult(event.getShotResult());
        dto.setShotZone(event.getShotZone());
        dto.setShotConverted(event.getShotConverted());
        dto.setActionSuccessful(event.getActionSuccessful());
        dto.setSanction(event.getSanction());
        dto.setFoulType(event.getFoulType());
        dto.setTurnoverReason(event.getTurnoverReason());

        dto.setParticipants(
                event.getParticipants().stream()
                        .map(EventParticipantDto::fromEntity)
                        .collect(Collectors.toSet()));
        dto.setUrl(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path(
                                "/institutions/{institutionId}/teams/{teamId}/matches/{matchId}/events/{eventId}")
                        .buildAndExpand(
                                event.getMatch().getTeam().getInstitution().getId(),
                                event.getMatch().getTeam().getId(),
                                event.getMatch().getId(),
                                event.getId())
                        .toUri());
        return dto;
    }
}
