
package ar.edu.itba.pf.statis.training;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.training.dto.CreateTrainingTemplateRequest;
import ar.edu.itba.pf.statis.training.exception.TrainingTemplateConflictException;
import ar.edu.itba.pf.statis.training.exception.TrainingTemplateNotFoundException;

@Service
public class TrainingServiceImpl implements TrainingService {

    private final TrainingTemplateRepository trainingTemplateRepository;

    private final TeamService teamService;
    private final InstitutionService institutionService;
    private final AccessControlService accessControlService;

    public TrainingServiceImpl(TrainingTemplateRepository trainingTemplateRepository,
            TeamService teamService,
            AccessControlService accessControlService,
            InstitutionService institutionService) {
        this.trainingTemplateRepository = trainingTemplateRepository;
        this.teamService = teamService;
        this.institutionService = institutionService;
        this.accessControlService = accessControlService;
    }

    @Override
    public TrainingTemplate createTrainingTemplate(long institutionId,
            CreateTrainingTemplateRequest createTrainingTemplateRequest, long requesterId) {

        Institution institution = institutionService.getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        List<Team> teams = createTrainingTemplateRequest.getTeams().stream()
                .map((id) -> teamService.getTeamById(institutionId, id, requesterId)
                        .orElseThrow(() -> new TeamNotFoundException(id, institutionId)))
                .toList();

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        DayOfWeek day = createTrainingTemplateRequest.getDay();
        LocalTime time = createTrainingTemplateRequest.getTime();
        boolean conflict = trainingTemplateRepository.existsByInstitutionIdAndDayAndTimeAndTeams_IdIn(institutionId,
                day, time, createTrainingTemplateRequest.getTeams());

        if (conflict) {
            throw new TrainingTemplateConflictException(day, time);
        }

        TrainingTemplate trainingTemplate = new TrainingTemplate();
        trainingTemplate.setDay(createTrainingTemplateRequest.getDay());
        trainingTemplate.setTime(createTrainingTemplateRequest.getTime());
        trainingTemplate.setInstitution(institution);

        for (Team team : teams) {
            trainingTemplate.addTeam(team);
        }

        return trainingTemplateRepository.save(trainingTemplate);
    }

    @Override
    public void deleteTrainingTemplate(long institutionId, long templateId, long requesterId) {

        institutionService.getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        TrainingTemplate template = trainingTemplateRepository.findById(templateId)
                .orElseThrow(() -> new TrainingTemplateNotFoundException(templateId));

        trainingTemplateRepository.delete(template);
    }
}
