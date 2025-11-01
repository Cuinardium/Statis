
package ar.edu.itba.pf.statis.training.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private List<Long> teams;
}
