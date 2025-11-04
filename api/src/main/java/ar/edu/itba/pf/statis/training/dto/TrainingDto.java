package ar.edu.itba.pf.statis.training.dto;

import ar.edu.itba.pf.statis.training.Training;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainingDto {

    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Long trainingTemplateId;
    private Set<Long> teamIds;
    private URI url;

    public static TrainingDto fromModel(Training training) {
        TrainingDto dto = new TrainingDto();
        dto.setId(training.getId());
        dto.setDate(training.getDate());
        dto.setTime(training.getTrainingTemplate().getTime());
        dto.setTrainingTemplateId(training.getTrainingTemplate().getId());
        dto.setTeamIds(
                training.getTrainingTemplate().getTeams().stream()
                        .map(team -> team.getId())
                        .collect(Collectors.toSet()));
        dto.setUrl(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/institutions/{institutionId}/trainings/{id}")
                        .buildAndExpand(
                                training.getTrainingTemplate().getInstitution().getId(),
                                training.getId())
                        .toUri());
        return dto;
    }
}
