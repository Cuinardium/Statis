
package ar.edu.itba.pf.statis.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CreateTeamRequest
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTeamRequest {

    @NotBlank(message = "Team name cannot be blank")
    @Size(min = 1, max = 100, message = "Team name must be between 1 and 100 characters")
    private String name;
}
