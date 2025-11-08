package ar.edu.itba.pf.statis.match.assignment.dto;

import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.team.membership.TeamRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentDto {

    private Long matchId;
    private Long userId;
    private String name;
    private LocalDate birthDate;
    private TeamRole teamRole;
    private Integer shirtNumber;

    private URI url;

    public static AssignmentDto fromEntity(Assignment assignment) {

        URI url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(
                        "/institutions/{institutionId}/teams/{teamId}/matches/{matchId}/players/{playerId}")
                .buildAndExpand(
                        assignment.getMatch().getTeam().getInstitution().getId(),
                        assignment.getMatch().getTeam().getId(),
                        assignment.getMatch().getId(),
                        assignment.getId().getUserId())
                .toUri();

        return new AssignmentDto(
                assignment.getId().getMatchId(),
                assignment.getId().getUserId(),
                assignment.getUser().getName(),
                assignment.getUser().getBirthDate(),
                assignment.getTeamRole(),
                assignment.getShirtNumber(),
                url);
    }
}
