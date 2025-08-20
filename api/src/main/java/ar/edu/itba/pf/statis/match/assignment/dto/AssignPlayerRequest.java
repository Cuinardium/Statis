package ar.edu.itba.pf.statis.match.assignment.dto;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignPlayerRequest {

    @NotNull(message = "Player ID is required")
    private Long playerId;
}