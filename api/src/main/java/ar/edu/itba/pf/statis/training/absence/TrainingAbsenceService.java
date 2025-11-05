
package ar.edu.itba.pf.statis.training.absence;

import java.util.List;

import ar.edu.itba.pf.statis.training.absence.dto.CreateTrainingAbsenceRequest;

public interface TrainingAbsenceService {

    /**
     * Creates a new Training absence
     * @param institutionId The ID of the institution.
     * @param trainingId The ID of the training.
     * @param createTrainingAbsenceRequest The training absence data.
     * @param requesterId The ID of the user making the request.
     * @return The created training absence entity.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     * @throws ar.edu.itba.pf.statis.training.exception.TrainingNotFoundException if training does not exist
     * @throws ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException if user is not team member of any team in training
     * @throws ar.edu.itba.pf.statis.user.exception.NotUserException if user is not the user
     * @throws ar.edu.itba.pf.statis.training.absence.exception.AlreadyAbsentException if the user was already absent
     * @throws ar.edu.itba.pf.statis.user.exception.UserNotFoundException if user does not exist (?)
     */
    TrainingAbsence createTrainingAbsence(long institutionId, long trainingId, CreateTrainingAbsenceRequest createTrainingAbsenceRequest, long requesterId);

    /**
     * Deletes an existing Training absence within a training
     * @param institutionId The ID of the institution.
     * @param trainingId The ID of the training.
     * @param userId The ID of the user absent.
     * @param requesterId The ID of the user making the request.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     * @throws ar.edu.itba.pf.statis.training.exception.TrainingNotFoundException if training does not exist
     * @throws ar.edu.itba.pf.statis.user.exception.NotUserException if user is not the user
     */
    void deleteTrainingAbsence(long institutionId, long trainingId, long userId, long requesterId);

    /**
     * Retrieves all training absences from a training
     * @param institutionId The ID of the institution.
     * @param trainingId The ID of the training.
     * @param requesterId The ID of the user making the request.
     * @return List of training templates from the institution.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     * @throws ar.edu.itba.pf.statis.training.exception.TrainingNotFoundException if training does not exist
     */
    List<TrainingAbsence> getTrainingAbsences(long institutionId, long trainingId, long requesterId);
}
