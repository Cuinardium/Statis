package ar.edu.itba.pf.statis.match.dto;

import ar.edu.itba.pf.statis.match.Match;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.net.URI;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatchDto {

    private Long id;
    private String opponent;
    private LocalDateTime datetime;
    private String location;
    private Long teamId;
    private URI url;

    public static MatchDto fromEntity(Match match) {
        MatchDto dto = new MatchDto();
        dto.setId(match.getId());
        dto.setOpponent(match.getOpponent());
        dto.setDatetime(match.getDatetime());
        dto.setLocation(match.getLocation());
        dto.setTeamId(match.getTeam().getId());
        dto.setUrl(URI.create("/institutions/" + match.getTeam().getInstitution().getId() + 
                   "/teams/" + match.getTeam().getId() + "/matches/" + match.getId()));
        return dto;
    }
}