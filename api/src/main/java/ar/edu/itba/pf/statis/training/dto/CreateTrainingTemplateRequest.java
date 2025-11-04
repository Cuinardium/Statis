package ar.edu.itba.pf.statis.training.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTrainingTemplateRequest {

    @NotNull
    private DayOfWeek day;

    @NotNull
    private LocalTime time;

    @NotEmpty
    @NotNull
    private List<@Positive(message = "Team ID must be positive") Long> teams;
}
