package ar.edu.itba.pf.statis.team.membership.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTeamMemberRequest {
    @Positive(message = "Shirt number must be a positive integer")
    @Min(value = 1, message = "Shirt number must be greater than 0")
    @Max(value = 99, message = "Shirt number must be less than 100")
    private int shirtNumber;
}
