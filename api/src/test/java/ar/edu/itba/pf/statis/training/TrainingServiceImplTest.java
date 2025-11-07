package ar.edu.itba.pf.statis.training;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingServiceImplTest {

    @Mock
    private TrainingTemplateRepository trainingTemplateRepository;
    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TeamService teamService;
    @Mock
    private InstitutionService institutionService;
    @Mock
    private AccessControlService accessControlService;

    @InjectMocks
    private TrainingServiceImpl ts;

    private static final long INSTITUTION_ID = 1L;
    private static final long REQUESTER_ID = 2L;
    private static final long TEAM_ID = 3L;
    private static final long TEMPLATE_ID = 4L;
    private static final long TRAINING_ID = 5L;

    // =========== create training template ==========================
    
    @Test
    void createTrainingTemplate_whenInstitutionNotFound_throwsInstitutionNotFoundException() {
        CreateTrainingTemplateRequest request = new CreateTrainingTemplateRequest(
                DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(TEAM_ID));
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(InstitutionNotFoundException.class, () -> 
                ts.createTrainingTemplate(INSTITUTION_ID, request, REQUESTER_ID));
    }

    @Test
    void createTrainingTemplate_whenTeamNotFound_throwsTeamNotFoundException() {
        CreateTrainingTemplateRequest request = new CreateTrainingTemplateRequest(
                DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(TEAM_ID));
        Institution institution = new Institution();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(teamService.getTeamById(INSTITUTION_ID, TEAM_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TeamNotFoundException.class, () -> 
                ts.createTrainingTemplate(INSTITUTION_ID, request, REQUESTER_ID));
    }

    @Test
    void createTrainingTemplate_whenNotAdmin_throwsNotInstitutionAdminException() {
        CreateTrainingTemplateRequest request = new CreateTrainingTemplateRequest(
                DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(TEAM_ID));
        Institution institution = new Institution();
        Team team = new Team();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(teamService.getTeamById(INSTITUTION_ID, TEAM_ID, REQUESTER_ID))
                .thenReturn(Optional.of(team));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID))
                .thenReturn(false);

        assertThrows(NotInstitutionAdminException.class, () -> 
                ts.createTrainingTemplate(INSTITUTION_ID, request, REQUESTER_ID));
    }

    @Test
    void createTrainingTemplate_whenConflict_throwsTrainingTemplateConflictException() {
        CreateTrainingTemplateRequest request = new CreateTrainingTemplateRequest(
                DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(TEAM_ID));
        Institution institution = new Institution();
        Team team = new Team();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(teamService.getTeamById(INSTITUTION_ID, TEAM_ID, REQUESTER_ID))
                .thenReturn(Optional.of(team));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID))
                .thenReturn(true);
        when(trainingTemplateRepository.existsByInstitutionIdAndDayAndTimeAndTeams_IdIn(
                INSTITUTION_ID, DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(TEAM_ID)))
                .thenReturn(true);

        assertThrows(TrainingTemplateConflictException.class, () -> 
                ts.createTrainingTemplate(INSTITUTION_ID, request, REQUESTER_ID));
    }
    
    @Test
    void createTrainingTemplate_whenSuccessful_callsSaveAndCreates3Trainings() {
        CreateTrainingTemplateRequest request = new CreateTrainingTemplateRequest(
                DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(TEAM_ID));
        Institution institution = new Institution();
        Team team = new Team();
        TrainingTemplate savedTemplate = new TrainingTemplate();
        savedTemplate.setId(TEMPLATE_ID);
        savedTemplate.setDay(DayOfWeek.MONDAY);
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(teamService.getTeamById(INSTITUTION_ID, TEAM_ID, REQUESTER_ID))
                .thenReturn(Optional.of(team));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID))
                .thenReturn(true);
        when(trainingTemplateRepository.existsByInstitutionIdAndDayAndTimeAndTeams_IdIn(
                INSTITUTION_ID, DayOfWeek.MONDAY, LocalTime.of(10, 0), List.of(TEAM_ID)))
                .thenReturn(false);
        when(trainingTemplateRepository.save(any(TrainingTemplate.class)))
                .thenReturn(savedTemplate);

        TrainingTemplate result = ts.createTrainingTemplate(INSTITUTION_ID, request, REQUESTER_ID);

        verify(trainingTemplateRepository).save(any(TrainingTemplate.class));
        verify(trainingRepository, times(3)).save(any(Training.class));
        assertEquals(savedTemplate, result);
    }

    // ============= delete training template ==============================

    @Test
    void deleteTrainingTemplate_whenInstitutionNotFound_throwsInstitutionNotFoundException() {
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(InstitutionNotFoundException.class, () -> 
                ts.deleteTrainingTemplate(INSTITUTION_ID, TEMPLATE_ID, REQUESTER_ID));
    }

    @Test
    void deleteTrainingTemplate_whenTemplateNotFound_throwsTrainingTemplateNotFoundException() {
        Institution institution = new Institution();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID))
                .thenReturn(true);
        when(trainingTemplateRepository.findById(TEMPLATE_ID))
                .thenReturn(Optional.empty());

        assertThrows(TrainingTemplateNotFoundException.class, () -> 
                ts.deleteTrainingTemplate(INSTITUTION_ID, TEMPLATE_ID, REQUESTER_ID));
    }

    @Test
    void deleteTrainingTemplate_whenNotInstitutionAdmin_throwsNotInstitutionAdminException() {
        Institution institution = new Institution();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID))
                .thenReturn(false);

        assertThrows(NotInstitutionAdminException.class, () -> 
                ts.deleteTrainingTemplate(INSTITUTION_ID, TEMPLATE_ID, REQUESTER_ID));
    }
    
    @Test
    void deleteTrainingTemplate_whenSuccessful_deletesTemplate() {
        Institution institution = new Institution();
        TrainingTemplate template = new TrainingTemplate();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(accessControlService.isAdmin(REQUESTER_ID, INSTITUTION_ID))
                .thenReturn(true);
        when(trainingTemplateRepository.findById(TEMPLATE_ID))
                .thenReturn(Optional.of(template));

        ts.deleteTrainingTemplate(INSTITUTION_ID, TEMPLATE_ID, REQUESTER_ID);

        verify(trainingTemplateRepository).delete(template);
    }

    // ============ get training templates ==================

    @Test
    void getTrainingTemplates_whenInstitutionNotFound_throwsInstitutionNotFoundException() {
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(InstitutionNotFoundException.class, () -> 
                ts.getTrainingTemplates(INSTITUTION_ID, REQUESTER_ID));
    }

    @Test
    void getTrainingTemplates_whenSuccessful_returnsTemplates() {
        Institution institution = new Institution();
        List<TrainingTemplate> expectedTemplates = List.of(new TrainingTemplate(), new TrainingTemplate());
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(trainingTemplateRepository.findByInstitutionId(INSTITUTION_ID))
                .thenReturn(expectedTemplates);

        List<TrainingTemplate> result = ts.getTrainingTemplates(INSTITUTION_ID, REQUESTER_ID);

        assertEquals(expectedTemplates, result);
    }

    // ================= create trainings ==============

    @Test
    void createTrainings_createsTrainingIn3WeeksForEachTemplate() {
        LocalDate today = LocalDate.now();
        DayOfWeek currentDay = today.getDayOfWeek();
        LocalDate targetDate = today.plusWeeks(3);
        
        TrainingTemplate template1 = new TrainingTemplate();
        template1.setId(1L);
        TrainingTemplate template2 = new TrainingTemplate();
        template2.setId(2L);
        List<TrainingTemplate> templates = List.of(template1, template2);
        
        when(trainingTemplateRepository.findByDay(currentDay))
                .thenReturn(templates);
        when(trainingRepository.existsByTrainingTemplateAndDate(template1, targetDate))
                .thenReturn(false);
        when(trainingRepository.existsByTrainingTemplateAndDate(template2, targetDate))
                .thenReturn(false);

        ts.createTrainings();

        verify(trainingRepository, times(2)).save(any(Training.class));
    }

    @Test
    void createTrainings_doesNotCreateNewTrainingIfAlreadyExists() {
        LocalDate today = LocalDate.now();
        DayOfWeek currentDay = today.getDayOfWeek();
        LocalDate targetDate = today.plusWeeks(3);
        
        TrainingTemplate template = new TrainingTemplate();
        template.setId(1L);
        List<TrainingTemplate> templates = List.of(template);
        
        when(trainingTemplateRepository.findByDay(currentDay))
                .thenReturn(templates);
        when(trainingRepository.existsByTrainingTemplateAndDate(template, targetDate))
                .thenReturn(true);

        ts.createTrainings();

        verify(trainingRepository, never()).save(any(Training.class));
    }

    // ================ find trainings ================

    @Test
    void findTrainings_whenInstitutionNotFound_throwsInstitutionNotFoundException() {
        TrainingQuery query = new TrainingQuery();
        Pageable pageable = mock(Pageable.class);
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(InstitutionNotFoundException.class, () -> 
                ts.findTrainings(INSTITUTION_ID, query, pageable, REQUESTER_ID));
    }

    @Test
    void findTrainings_whenTeamsSpecifiedAndAnyTeamNotFound_throwsTeamNotFoundException() {
        TrainingQuery query = new TrainingQuery(Set.of(TEAM_ID));
        Pageable pageable = mock(Pageable.class);
        Institution institution = new Institution();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(teamService.getTeamById(INSTITUTION_ID, TEAM_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TeamNotFoundException.class, () -> 
                ts.findTrainings(INSTITUTION_ID, query, pageable, REQUESTER_ID));
    }

    @Test
    void findTrainings_whenNoTeamsSpecified_returnsAll() {
        TrainingQuery query = new TrainingQuery();
        Pageable pageable = mock(Pageable.class);
        Institution institution = new Institution();
        Page<Training> expectedPage = new PageImpl<>(List.of(new Training()));
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(trainingRepository.findAll(Mockito.<Specification<Training>>any(), eq(pageable)))
                .thenReturn(expectedPage);

        Slice<Training> result = ts.findTrainings(INSTITUTION_ID, query, pageable, REQUESTER_ID);

        assertEquals(expectedPage, result);
    }

    @Test
    void findTrainings_whenTeamsSpecified_returnsFiltered() {
        TrainingQuery query = new TrainingQuery(Set.of(TEAM_ID));
        Pageable pageable = mock(Pageable.class);
        Institution institution = new Institution();
        Team team = new Team();
        Page<Training> expectedPage = new PageImpl<>(List.of(new Training()));
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(teamService.getTeamById(INSTITUTION_ID, TEAM_ID, REQUESTER_ID))
                .thenReturn(Optional.of(team));
        when(trainingRepository.findAll(Mockito.<Specification<Training>>any(), eq(pageable)))
                .thenReturn(expectedPage);

        Slice<Training> result = ts.findTrainings(INSTITUTION_ID, query, pageable, REQUESTER_ID);

        assertEquals(expectedPage, result);
    }

    // ====================== get training =====================

    @Test
    void getTrainingById_whenInstitutionNotFound_throwsInstitutionNotFoundException() {
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(InstitutionNotFoundException.class, () -> 
                ts.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID));
    }

    @Test
    void getTrainingById_whenTrainingNotFound_returnsEmptyOptional() {
        Institution institution = new Institution();
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(trainingRepository.findById(TRAINING_ID))
                .thenReturn(Optional.empty());

        Optional<Training> result = ts.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    void getTrainingById_whenTrainingFound_returnsTraining() {
        Institution institution = new Institution();
        Training expectedTraining = new Training();
        expectedTraining.setId(TRAINING_ID);
        
        when(institutionService.getInstitutionById(INSTITUTION_ID, REQUESTER_ID))
                .thenReturn(Optional.of(institution));
        when(trainingRepository.findById(TRAINING_ID))
                .thenReturn(Optional.of(expectedTraining));

        Optional<Training> result = ts.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID);

        assertTrue(result.isPresent());
        assertEquals(expectedTraining, result.get());
    }
}

