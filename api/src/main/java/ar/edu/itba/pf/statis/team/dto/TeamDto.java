
package ar.edu.itba.pf.statis.team.dto;

import java.net.URI;

import ar.edu.itba.pf.statis.team.Team;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * TeamDto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamDto {

    private Long id;
    private String name;

    // Links
    private URI url;

    public static TeamDto fromEntity(Team team) {
        TeamDto dto = new TeamDto();
        dto.setId(team.getId());
        dto.setName(team.getName());
        dto.setUrl(URI.create("/institutions/" + team.getInstitution().getId() + "/teams/" + team.getId()));
        return dto;
    }
    
}
