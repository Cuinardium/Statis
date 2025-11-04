package ar.edu.itba.pf.statis.training.dto;

import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.training.TrainingTemplate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainingTemplateDto {

    private Long id;
    private DayOfWeek day;
    private LocalTime time;
    private Long institutionId;
    private List<Long> teamIds;
    private URI url;

    public static TrainingTemplateDto fromModel(TrainingTemplate template) {
        TrainingTemplateDto dto = new TrainingTemplateDto();
        dto.setId(template.getId());
        dto.setDay(template.getDay());
        dto.setTime(template.getTime());
        dto.setInstitutionId(template.getInstitution().getId());
        dto.setTeamIds(template.getTeams().stream().map(Team::getId).collect(Collectors.toList()));
        dto.setUrl(
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/institutions/{institutionId}/training-templates/{id}")
                        .buildAndExpand(template.getInstitution().getId(), template.getId())
                        .toUri());
        return dto;
    }
}
