
package ar.edu.itba.pf.statis.team.membership.dto;

import ar.edu.itba.pf.statis.team.membership.TeamRole;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
    @Min(value = 1, message = "Shirt number must be greater than 0")
    @Max(value = 99, message = "Shirt number must be less than 100")
    private int shirtNumber;

    @NotNull
    private TeamRole role;
}
