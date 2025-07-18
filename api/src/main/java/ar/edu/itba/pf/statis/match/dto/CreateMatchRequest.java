package ar.edu.itba.pf.statis.match.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateMatchRequest {

    @NotBlank(message = "Opponent cannot be blank")
    @Size(min = 1, max = 100, message = "Opponent name must be between 1 and 100 characters")
    private String opponent;

    @NotNull(message = "Match datetime is required")
    @Future(message = "Match datetime must be in the future")
    private LocalDateTime datetime;

    @NotBlank(message = "Location cannot be blank")
    @Size(min = 1, max = 200, message = "Location must be between 1 and 200 characters")
    private String location;
}