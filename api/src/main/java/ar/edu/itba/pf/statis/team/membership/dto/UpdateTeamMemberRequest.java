package ar.edu.itba.pf.statis.team.membership.dto;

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
    private int shirtNumber;
}
