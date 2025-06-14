package ar.edu.itba.pf.statis.team.dto;

import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** TeamQuery */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamQuery {

    @Positive(message = "userId must be a positive number")
    private Long userId;
}
