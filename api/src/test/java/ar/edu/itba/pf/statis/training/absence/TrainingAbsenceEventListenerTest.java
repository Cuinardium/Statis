package ar.edu.itba.pf.statis.training.absence;

import ar.edu.itba.pf.statis.team.membership.TeamMemberRepository;
import ar.edu.itba.pf.statis.team.membership.events.UserRemovedFromTeamEvent;
import ar.edu.itba.pf.statis.training.Training;
import ar.edu.itba.pf.statis.training.TrainingTemplate;
import ar.edu.itba.pf.statis.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingAbsenceEventListenerTest {

    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_TEAM_ID = 2L;
    private static final Long TEST_INSTITUTION_ID = 3L;
    private static final Long TEST_TRAINING_ID = 4L;
    private static final Long TEST_TRAINING_TEMPLATE_ID = 5L;

    @Mock
    private TrainingAbsenceRepository trainingAbsenceRepository;

    @Mock
    private TeamMemberRepository teamMemberRepository;

    @InjectMocks
    private TrainingAbsenceEventListener trainingAbsenceEventListener;

    private UserRemovedFromTeamEvent event;
    private TrainingAbsence trainingAbsence;
    private Training training;
    private TrainingTemplate trainingTemplate;
    private User user;

    @BeforeEach
    void setUp() {
        event = new UserRemovedFromTeamEvent(this, TEST_USER_ID, TEST_TEAM_ID, TEST_INSTITUTION_ID);

        user = new User();
        user.setId(TEST_USER_ID);

        training = new Training();
        training.setId(TEST_TRAINING_ID);

        trainingTemplate = new TrainingTemplate();
        trainingTemplate.setId(TEST_TRAINING_TEMPLATE_ID);
        training.setTrainingTemplate(trainingTemplate);

        TrainingAbsenceId absenceId = new TrainingAbsenceId();
        absenceId.setTrainingId(TEST_TRAINING_ID);
        absenceId.setUserId(TEST_USER_ID);

        trainingAbsence = new TrainingAbsence();
        trainingAbsence.setId(absenceId);
        trainingAbsence.setTraining(training);
        trainingAbsence.setUser(user);
        trainingAbsence.setReason("Test reason");
    }

    @Test
    public void handleUserRemovedFromTeam_shouldDeleteAbsence_whenUserNotMemberOfAnyOtherTeam() {
        // Mock repository to return the absence
        when(trainingAbsenceRepository.findByUserIdAndTrainingTemplateTeamsId(TEST_USER_ID, TEST_TEAM_ID))
                .thenReturn(List.of(trainingAbsence));

        // Mock that user is not a member of any other team in this training
        when(teamMemberRepository.existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID))
                .thenReturn(false);

        // Execute the event handler
        trainingAbsenceEventListener.handleUserRemovedFromTeam(event);

        // Verify that the absence is deleted
        verify(trainingAbsenceRepository).delete(trainingAbsence);
        verify(teamMemberRepository).existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID);
    }

    @Test
    public void handleUserRemovedFromTeam_shouldNotDeleteAbsence_whenUserStillMemberOfOtherTeam() {
        // Mock repository to return the absence
        when(trainingAbsenceRepository.findByUserIdAndTrainingTemplateTeamsId(TEST_USER_ID, TEST_TEAM_ID))
                .thenReturn(List.of(trainingAbsence));

        // Mock that user is still a member of another team in this training
        when(teamMemberRepository.existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID))
                .thenReturn(true);

        // Execute the event handler
        trainingAbsenceEventListener.handleUserRemovedFromTeam(event);

        // Verify that the absence is NOT deleted
        verify(trainingAbsenceRepository, never()).delete(any());
        verify(teamMemberRepository).existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID);
    }

    @Test
    public void handleUserRemovedFromTeam_shouldHandleMultipleAbsences() {
        // Create a second absence
        TrainingAbsenceId absenceId2 = new TrainingAbsenceId();
        absenceId2.setTrainingId(100L);
        absenceId2.setUserId(TEST_USER_ID);

        Training training2 = new Training();
        training2.setId(100L);

        TrainingAbsence trainingAbsence2 = new TrainingAbsence();
        trainingAbsence2.setId(absenceId2);
        trainingAbsence2.setTraining(training2);
        trainingAbsence2.setUser(user);
        trainingAbsence2.setReason("Test reason 2");

        List<TrainingAbsence> absences = List.of(trainingAbsence, trainingAbsence2);

        // Mock repository to return both absences
        when(trainingAbsenceRepository.findByUserIdAndTrainingTemplateTeamsId(TEST_USER_ID, TEST_TEAM_ID))
                .thenReturn(absences);

        // Mock that user is not a member of any other team in either training
        when(teamMemberRepository.existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID))
                .thenReturn(false);
        when(teamMemberRepository.existsByUserIdAndTrainingId(TEST_USER_ID, 100L))
                .thenReturn(false);

        // Execute the event handler
        trainingAbsenceEventListener.handleUserRemovedFromTeam(event);

        // Verify that both absences are deleted
        verify(trainingAbsenceRepository).delete(trainingAbsence);
        verify(trainingAbsenceRepository).delete(trainingAbsence2);
        verify(teamMemberRepository).existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID);
        verify(teamMemberRepository).existsByUserIdAndTrainingId(TEST_USER_ID, 100L);
    }

    @Test
    public void handleUserRemovedFromTeam_shouldHandleNoAbsences() {
        // Mock repository to return no absences
        when(trainingAbsenceRepository.findByUserIdAndTrainingTemplateTeamsId(TEST_USER_ID, TEST_TEAM_ID))
                .thenReturn(List.of());

        // Execute the event handler
        trainingAbsenceEventListener.handleUserRemovedFromTeam(event);

        // Verify that no delete operations are performed
        verify(trainingAbsenceRepository, never()).delete(any());
        verify(teamMemberRepository, never()).existsByUserIdAndTrainingId(anyLong(), anyLong());
    }

    @Test
    public void handleUserRemovedFromTeam_shouldHandleMixedScenario() {
        // Create a second absence
        TrainingAbsenceId absenceId2 = new TrainingAbsenceId();
        absenceId2.setTrainingId(100L);
        absenceId2.setUserId(TEST_USER_ID);

        Training training2 = new Training();
        training2.setId(100L);

        TrainingAbsence trainingAbsence2 = new TrainingAbsence();
        trainingAbsence2.setId(absenceId2);
        trainingAbsence2.setTraining(training2);
        trainingAbsence2.setUser(user);
        trainingAbsence2.setReason("Test reason 2");

        List<TrainingAbsence> absences = List.of(trainingAbsence, trainingAbsence2);

        // Mock repository to return both absences
        when(trainingAbsenceRepository.findByUserIdAndTrainingTemplateTeamsId(TEST_USER_ID, TEST_TEAM_ID))
                .thenReturn(absences);

        // Mock that user is not a member of any other team in first training
        // but is still a member of another team in second training
        when(teamMemberRepository.existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID))
                .thenReturn(false);
        when(teamMemberRepository.existsByUserIdAndTrainingId(TEST_USER_ID, 100L))
                .thenReturn(true);

        // Execute the event handler
        trainingAbsenceEventListener.handleUserRemovedFromTeam(event);

        // Verify that only the first absence is deleted
        verify(trainingAbsenceRepository).delete(trainingAbsence);
        verify(trainingAbsenceRepository, never()).delete(trainingAbsence2);
        verify(teamMemberRepository).existsByUserIdAndTrainingId(TEST_USER_ID, TEST_TRAINING_ID);
        verify(teamMemberRepository).existsByUserIdAndTrainingId(TEST_USER_ID, 100L);
    }
}