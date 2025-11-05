package ar.edu.itba.pf.statis.training.absence.dto;

import ar.edu.itba.pf.statis.training.absence.TrainingAbsence;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainingAbsenceDto {

    private Long trainingId;
    private Long userId;
    private String reason;
    private URI url;

    public static TrainingAbsenceDto fromModel(TrainingAbsence trainingAbsence) {
        TrainingAbsenceDto dto = new TrainingAbsenceDto();
        dto.setTrainingId(trainingAbsence.getId().getTrainingId());
        dto.setUserId(trainingAbsence.getId().getUserId());
        dto.setReason(trainingAbsence.getReason());
        dto.setUrl(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/institutions/{institutionId}/trainings/{trainingId}/absences/{userId}")
                        .buildAndExpand(
                                trainingAbsence.getTraining().getTrainingTemplate().getInstitution().getId(),
                                trainingAbsence.getId().getTrainingId(),
                                trainingAbsence.getId().getUserId())
                        .toUri());
        return dto;
    }
}