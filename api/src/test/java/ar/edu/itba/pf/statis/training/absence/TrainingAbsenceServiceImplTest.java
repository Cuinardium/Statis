

package ar.edu.itba.pf.statis.training.absence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;
import ar.edu.itba.pf.statis.training.Training;
import ar.edu.itba.pf.statis.training.TrainingService;
import ar.edu.itba.pf.statis.training.TrainingTemplate;
import ar.edu.itba.pf.statis.training.absence.dto.CreateTrainingAbsenceRequest;
import ar.edu.itba.pf.statis.training.absence.exception.AlreadyAbsentException;
import ar.edu.itba.pf.statis.training.exception.TrainingNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.NotUserException;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TrainingAbsenceServiceImplTest {

    @Mock
    private TrainingAbsenceRepository trainingAbsenceRepository;

    @Mock
    private TrainingService trainingService;
    @Mock
    private UserService userService;
    @Mock
    private AccessControlService accessControlService;

    @InjectMocks
    private TrainingAbsenceServiceImpl ta;

    private static final long INSTITUTION_ID = 1L;
    private static final long TRAINING_ID = 2L;
    private static final long USER_ID = 3L;
    private static final long REQUESTER_ID = 3L;
    private static final long TEAM_ID = 4L;
    private static final long DIFFERENT_USER_ID = 5L;

    // =============== create training absence ==================

    @Test
    void createTrainingAbsence_whenInstitutionNotFound_throwsTrainingNotFoundException() {
        CreateTrainingAbsenceRequest request = new CreateTrainingAbsenceRequest(USER_ID, "Sick");
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> 
                ta.createTrainingAbsence(INSTITUTION_ID, TRAINING_ID, request, REQUESTER_ID));
    }
    
    @Test
    void createTrainingAbsence_whenTrainingNotFound_throwsTrainingNotFoundException() {
        CreateTrainingAbsenceRequest request = new CreateTrainingAbsenceRequest(USER_ID, "Sick");
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> 
                ta.createTrainingAbsence(INSTITUTION_ID, TRAINING_ID, request, REQUESTER_ID));
    }

    @Test
    void createTrainingAbsence_whenNotTeamMember_throwsNotTeamMemberException() {
        CreateTrainingAbsenceRequest request = new CreateTrainingAbsenceRequest(USER_ID, "Sick");
        Training training = new Training();
        TrainingTemplate template = new TrainingTemplate();
        Team team = new Team();
        team.setId(TEAM_ID);
        template.setTeams(Set.of(team));
        training.setTrainingTemplate(template);
        User user = new User();
        user.setId(USER_ID);
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));
        when(userService.getUserById(USER_ID, REQUESTER_ID))
                .thenReturn(Optional.of(user));
        when(accessControlService.isTeamMember(USER_ID, TEAM_ID))
                .thenReturn(false);

        assertThrows(NotTeamMemberException.class, () -> 
                ta.createTrainingAbsence(INSTITUTION_ID, TRAINING_ID, request, REQUESTER_ID));
    }

    @Test
    void createTrainingAbsence_whenCallingUserIsNotTheUser_throwsNotUserException() {
        CreateTrainingAbsenceRequest request = new CreateTrainingAbsenceRequest(DIFFERENT_USER_ID, "Sick");
        Training training = new Training();
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));

        assertThrows(NotUserException.class, () -> 
                ta.createTrainingAbsence(INSTITUTION_ID, TRAINING_ID, request, REQUESTER_ID));
    }

    @Test
    void createTrainingAbsence_whenAbsenceAlreadyDeclared_throwsAlreadyAbsentException() {
        CreateTrainingAbsenceRequest request = new CreateTrainingAbsenceRequest(USER_ID, "Sick");
        Training training = new Training();
        TrainingTemplate template = new TrainingTemplate();
        Team team = new Team();
        team.setId(TEAM_ID);
        template.setTeams(Set.of(team));
        training.setTrainingTemplate(template);
        User user = new User();
        user.setId(USER_ID);
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));
        when(userService.getUserById(USER_ID, REQUESTER_ID))
                .thenReturn(Optional.of(user));
        when(accessControlService.isTeamMember(USER_ID, TEAM_ID))
                .thenReturn(true);
        when(trainingAbsenceRepository.existsById(any(TrainingAbsenceId.class)))
                .thenReturn(true);

        assertThrows(AlreadyAbsentException.class, () -> 
                ta.createTrainingAbsence(INSTITUTION_ID, TRAINING_ID, request, REQUESTER_ID));
    }

    @Test
    void createTrainingAbsence_whenUserNotFound_throwsUserNotFoundException() {
        CreateTrainingAbsenceRequest request = new CreateTrainingAbsenceRequest(USER_ID, "Sick");
        Training training = new Training();
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));
        when(userService.getUserById(USER_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> 
                ta.createTrainingAbsence(INSTITUTION_ID, TRAINING_ID, request, REQUESTER_ID));
    }
    
    @Test
    void createTrainingAbsence_whenSuccessful_savesInRepository() {
        CreateTrainingAbsenceRequest request = new CreateTrainingAbsenceRequest(USER_ID, "Sick");
        Training training = new Training();
        TrainingTemplate template = new TrainingTemplate();
        Team team = new Team();
        team.setId(TEAM_ID);
        template.setTeams(Set.of(team));
        training.setTrainingTemplate(template);
        User user = new User();
        user.setId(USER_ID);
        TrainingAbsence savedAbsence = new TrainingAbsence();
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));
        when(userService.getUserById(USER_ID, REQUESTER_ID))
                .thenReturn(Optional.of(user));
        when(accessControlService.isTeamMember(USER_ID, TEAM_ID))
                .thenReturn(true);
        when(trainingAbsenceRepository.existsById(any(TrainingAbsenceId.class)))
                .thenReturn(false);
        when(trainingAbsenceRepository.save(any(TrainingAbsence.class)))
                .thenReturn(savedAbsence);

        TrainingAbsence result = ta.createTrainingAbsence(INSTITUTION_ID, TRAINING_ID, request, REQUESTER_ID);

        verify(trainingAbsenceRepository).save(any(TrainingAbsence.class));
        assertEquals(savedAbsence, result);
    }

    // =============== delete training absence =================

    @Test
    void deleteTrainingAbsence_whenInstitutionNotFound_throwsTrainingNotFoundException() {
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> 
                ta.deleteTrainingAbsence(INSTITUTION_ID, TRAINING_ID, USER_ID, REQUESTER_ID));
    }

    @Test
    void deleteTrainingAbsence_whenTrainingNotFound_throwsTrainingNotFoundException() {
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> 
                ta.deleteTrainingAbsence(INSTITUTION_ID, TRAINING_ID, USER_ID, REQUESTER_ID));
    }

    @Test
    void deleteTrainingAbsence_whenCallingUserIsNotTheUser_throwsNotUserException() {
        Training training = new Training();
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));

        assertThrows(NotUserException.class, () -> 
                ta.deleteTrainingAbsence(INSTITUTION_ID, TRAINING_ID, DIFFERENT_USER_ID, REQUESTER_ID));
    }

    @Test
    void deleteTrainingAbsence_whenSuccessful_deletesInRepository() {
        Training training = new Training();
        TrainingAbsence existingAbsence = new TrainingAbsence();
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));
        when(trainingAbsenceRepository.findById(any(TrainingAbsenceId.class)))
                .thenReturn(Optional.of(existingAbsence));

        ta.deleteTrainingAbsence(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID, REQUESTER_ID);

        verify(trainingAbsenceRepository).delete(existingAbsence);
    }

    // ============== get training absences ====================

    @Test
    void getTrainingAbsences_whenInstitutionNotFound_throwsTrainingNotFoundException() {
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> 
                ta.getTrainingAbsences(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID));
    }

    @Test
    void getTrainingAbsences_whenTrainingNotFound_throwsTrainingNotFoundException() {
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> 
                ta.getTrainingAbsences(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID));
    }

    @Test
    void getTrainingAbsences_whenSuccessful_returnsAbsences() {
        Training training = new Training();
        List<TrainingAbsence> expectedAbsences = List.of(new TrainingAbsence(), new TrainingAbsence());
        
        when(trainingService.getTrainingById(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID))
                .thenReturn(Optional.of(training));
        when(trainingAbsenceRepository.findById_TrainingId(TRAINING_ID))
                .thenReturn(expectedAbsences);

        List<TrainingAbsence> result = ta.getTrainingAbsences(INSTITUTION_ID, TRAINING_ID, REQUESTER_ID);

        assertEquals(expectedAbsences, result);
    }
}
