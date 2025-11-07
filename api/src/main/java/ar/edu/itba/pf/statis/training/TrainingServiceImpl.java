package ar.edu.itba.pf.statis.training;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.training.dto.CreateTrainingTemplateRequest;
import ar.edu.itba.pf.statis.training.dto.TrainingQuery;
import ar.edu.itba.pf.statis.training.exception.TrainingTemplateConflictException;
import ar.edu.itba.pf.statis.training.exception.TrainingTemplateNotFoundException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class TrainingServiceImpl implements TrainingService {

    private final TrainingTemplateRepository trainingTemplateRepository;
    private final TrainingRepository trainingRepository;

    private final TeamService teamService;
    private final InstitutionService institutionService;
    private final AccessControlService accessControlService;

    public TrainingServiceImpl(
            TrainingTemplateRepository trainingTemplateRepository,
            TeamService teamService,
            AccessControlService accessControlService,
            InstitutionService institutionService,
            TrainingRepository trainingRepository) {
        this.trainingTemplateRepository = trainingTemplateRepository;
        this.trainingRepository = trainingRepository;
        this.teamService = teamService;
        this.institutionService = institutionService;
        this.accessControlService = accessControlService;
    }

    @Override
    @Transactional
    public TrainingTemplate createTrainingTemplate(
            long institutionId,
            CreateTrainingTemplateRequest createTrainingTemplateRequest,
            long requesterId) {

        Institution institution = institutionService
                .getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        List<Team> teams = createTrainingTemplateRequest.getTeams().stream()
                .map(
                        (id) -> teamService
                                .getTeamById(institutionId, id, requesterId)
                                .orElseThrow(
                                        () -> new TeamNotFoundException(
                                                id, institutionId)))
                .toList();

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        DayOfWeek day = createTrainingTemplateRequest.getDay();
        LocalTime time = createTrainingTemplateRequest.getTime();
        boolean conflict = trainingTemplateRepository.existsByInstitutionIdAndDayAndTimeAndTeams_IdIn(
                institutionId, day, time, createTrainingTemplateRequest.getTeams());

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

        TrainingTemplate template = trainingTemplateRepository.save(trainingTemplate);

        // Add training in the next 3 weeks
        LocalDate today = LocalDate.now();
        LocalDate nextDate = today.with(TemporalAdjusters.nextOrSame(template.getDay()));
        createTrainingFromTemplate(template, nextDate);
        createTrainingFromTemplate(template, nextDate.plusWeeks(1));
        createTrainingFromTemplate(template, nextDate.plusWeeks(2));

        return template;
    }

    @Override
    @Transactional
    public void deleteTrainingTemplate(long institutionId, long templateId, long requesterId) {

        institutionService
                .getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        TrainingTemplate template = trainingTemplateRepository
                .findById(templateId)
                .orElseThrow(() -> new TrainingTemplateNotFoundException(templateId));

        template.removeTeams();
        trainingTemplateRepository.delete(template);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingTemplate> getTrainingTemplates(long institutionId, long requesterId) {

        institutionService
                .getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        return trainingTemplateRepository.findByInstitutionId(institutionId);
    }

    @Override
    @Transactional
    public void createTrainings() {
        LocalDate today = LocalDate.now();
        DayOfWeek currentDay = DayOfWeek.from(today);
        LocalDate targetTrainingDate = today.plusWeeks(3);

        List<TrainingTemplate> templates = trainingTemplateRepository.findByDay(currentDay);

        for (TrainingTemplate template : templates) {
            boolean trainingExists = trainingRepository.existsByTrainingTemplateAndDate(
                    template, targetTrainingDate);

            if (!trainingExists) {
                createTrainingFromTemplate(template, targetTrainingDate);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Slice<Training> findTrainings(
            long institutionId, TrainingQuery query, Pageable pageable, long requesterId) {

        institutionService
                .getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Build specification
        Specification<Training> spec = Specification.where(TrainingSpecifications.byInstitution(institutionId))
                .and(TrainingSpecifications.isFutureTraining(LocalDate.now()));

        // Add team filter if team IDs are provided
        Set<Long> teamIds = query.getTeamIds();
        if (teamIds != null && !teamIds.isEmpty()) {
            teamIds.forEach(
                    teamId -> teamService
                            .getTeamById(institutionId, teamId, requesterId)
                            .orElseThrow(
                                    () -> new TeamNotFoundException(
                                            teamId, institutionId)));

            spec = spec.and(TrainingSpecifications.byTeamIds(teamIds));
        }

        return trainingRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Training> getTrainingById(long institutionId, long trainingId, long requesterId) {
        institutionService
                .getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        return trainingRepository.findById(trainingId);
    }

    private void createTrainingFromTemplate(TrainingTemplate template, LocalDate date) {
        Training training = new Training();
        training.setDate(date);
        template.addTraining(training);

        trainingRepository.save(training);
    }
}
