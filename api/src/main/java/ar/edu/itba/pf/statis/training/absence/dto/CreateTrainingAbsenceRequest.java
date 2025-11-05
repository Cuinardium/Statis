package ar.edu.itba.pf.statis.training.absence.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTrainingAbsenceRequest {

    @Positive(message = "User ID must be a positive number")
    private long userId;

    @NotBlank(message = "Reason cannot be blank")
    @Size(min = 1, max = 1000, message = "Team name must be between 1 and 1000 characters")
    private String reason;
}
