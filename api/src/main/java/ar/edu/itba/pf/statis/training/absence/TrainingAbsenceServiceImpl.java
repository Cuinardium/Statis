package ar.edu.itba.pf.statis.training.absence;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;
import ar.edu.itba.pf.statis.training.Training;
import ar.edu.itba.pf.statis.training.TrainingService;
import ar.edu.itba.pf.statis.training.absence.dto.CreateTrainingAbsenceRequest;
import ar.edu.itba.pf.statis.training.absence.exception.AlreadyAbsentException;
import ar.edu.itba.pf.statis.training.exception.TrainingNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.NotUserException;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TrainingAbsenceServiceImpl implements TrainingAbsenceService {

    private final TrainingAbsenceRepository trainingAbsenceRepository;

    private final TrainingService trainingService;
    private final UserService userService;
    private final AccessControlService accessControlService;

    public TrainingAbsenceServiceImpl(
            TrainingAbsenceRepository trainingAbsenceRepository,
            TrainingService trainingService,
            UserService userService,
            AccessControlService accessControlService) {
        this.trainingAbsenceRepository = trainingAbsenceRepository;
        this.trainingService = trainingService;
        this.userService = userService;
        this.accessControlService = accessControlService;
    }

    @Override
    @Transactional
    public TrainingAbsence createTrainingAbsence(
            long institutionId,
            long trainingId,
            CreateTrainingAbsenceRequest createTrainingAbsenceRequest,
            long requesterId) {
        Training training =
                trainingService
                        .getTrainingById(institutionId, trainingId, requesterId)
                        .orElseThrow(() -> new TrainingNotFoundException(trainingId));

        if (createTrainingAbsenceRequest.getUserId() != requesterId) {
            throw new NotUserException(requesterId, createTrainingAbsenceRequest.getUserId());
        }

        User user =
                userService
                        .getUserById(createTrainingAbsenceRequest.getUserId(), requesterId)
                        .orElseThrow(
                                () ->
                                        UserNotFoundException.byId(
                                                createTrainingAbsenceRequest.getUserId()));

        boolean isTeamMember =
                training.getTrainingTemplate().getTeams().stream()
                        .anyMatch(
                                team ->
                                        accessControlService.isTeamMember(
                                                user.getId(), team.getId()));

        if (!isTeamMember) {
            throw new NotTeamMemberException(user.getId(), trainingId);
        }

        TrainingAbsenceId absenceId = new TrainingAbsenceId();
        absenceId.setTrainingId(trainingId);
        absenceId.setUserId(user.getId());

        if (trainingAbsenceRepository.existsById(absenceId)) {
            throw new AlreadyAbsentException(user.getId(), trainingId);
        }

        TrainingAbsence trainingAbsence = new TrainingAbsence();
        trainingAbsence.setId(absenceId);
        trainingAbsence.setUser(user);
        trainingAbsence.setReason(createTrainingAbsenceRequest.getReason());

        training.addAbsence(trainingAbsence);
        return trainingAbsenceRepository.save(trainingAbsence);
    }

    @Override
    @Transactional
    public void deleteTrainingAbsence(long institutionId, long trainingId, long userId, long requesterId) {
        Training training =
                trainingService
                        .getTrainingById(institutionId, trainingId, requesterId)
                        .orElseThrow(() -> new TrainingNotFoundException(trainingId));

        if (userId != requesterId) {
            throw new NotUserException(requesterId, userId);
        }

        TrainingAbsenceId absenceId = new TrainingAbsenceId();
        absenceId.setTrainingId(trainingId);
        absenceId.setUserId(requesterId);

        Optional<TrainingAbsence> maybeTrainingAbsence =
                trainingAbsenceRepository
                        .findById(absenceId);

        if (maybeTrainingAbsence.isEmpty()) {
            return;
        }

        TrainingAbsence trainingAbsence = maybeTrainingAbsence.get();

        training.removeAbsence(trainingAbsence);
        trainingAbsenceRepository.delete(trainingAbsence);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingAbsence> getTrainingAbsences(
            long institutionId, long trainingId, long requesterId) {
        trainingService
                .getTrainingById(institutionId, trainingId, requesterId)
                .orElseThrow(() -> new TrainingNotFoundException(trainingId));

        return trainingAbsenceRepository.findById_TrainingId(trainingId);
    }
}
