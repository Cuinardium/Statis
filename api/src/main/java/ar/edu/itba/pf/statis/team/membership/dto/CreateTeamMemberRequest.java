
package ar.edu.itba.pf.statis.team.membership.dto;

import ar.edu.itba.pf.statis.team.membership.TeamRole;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTeamMemberRequest {

    @Positive(message = "User ID must be a positive number")
    private long userId;

    @Positive(message = "Shirt number must be a positive number")
    private int shirtNumber;

    private TeamRole role;
}
