package ar.edu.itba.pf.statis.team.membership.dto;

import ar.edu.itba.pf.statis.team.membership.TeamMember;
import ar.edu.itba.pf.statis.team.membership.TeamRole;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** TeamMemberDto */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamMemberDto {

    private long userId;
    private long teamId;

    private int shirtNumber;
    private TeamRole teamRole;

    // Links
    private URI url;

    public static TeamMemberDto fromModel(TeamMember teamMember) {
        URI url =
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/institutions/{institutionId}/teams/{teamId}/members/{userId}")
                        .buildAndExpand(
                                teamMember.getTeam().getInstitution().getId(),
                                teamMember.getTeam().getId(),
                                teamMember.getUser().getId())
                        .toUri();
        return new TeamMemberDto(
                teamMember.getUser().getId(),
                teamMember.getTeam().getId(),
                teamMember.getShirtNumber(),
                teamMember.getTeamRole(),
                url);
    }
}
