
package ar.edu.itba.pf.statis.training;

import java.util.List;
import java.util.Optional;

import ar.edu.itba.pf.statis.training.dto.CreateTrainingTemplateRequest;
import ar.edu.itba.pf.statis.training.dto.TrainingQuery;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface TrainingService {

    /**
     * Creates a new Training Template within an institution
     * @param institutionId The ID of the institution.
     * @param createTrainingTemplateRequest The training template data.
     * @param requesterId The ID of the user making the request.
     * @return The created training template entity.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if any team in the request does not exist.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.training.exception.TrainingTemplateConflictException if the date and time conflicts with another training within any team.
     */
    TrainingTemplate createTrainingTemplate(long institutionId, CreateTrainingTemplateRequest createTrainingTemplateRequest, long requesterId);

    /**
     * Deletes an existing Training Template within an institution
     * @param institutionId The ID of the institution.
     * @param templateId The ID of the template.
     * @param requesterId The ID of the user making the request.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     * @throws ar.edu.itba.pf.statis.training.exception.TrainingTemplateNotFoundException if the template does not exist.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the requester is not an admin of the institution.
     */
    void deleteTrainingTemplate(long institutionId, long templateId, long requesterId);

    /**
     * Retrieves all training templates from an institution
     * @param institutionId The ID of the institution.
     * @param requesterId The ID of the user making the request.
     * @return List of training templates from the institution.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     */
    List<TrainingTemplate> getTrainingTemplates(long institutionId, long requesterId);

    /**
     * Creates trainings based on templates for the current day of the week
     * This method is intended to be run daily to handle training templates
     */
    void createTrainings();

    /**
     * Finds future trainings within an institution with optional team filtering
     * @param institutionId The ID of the institution.
     * @param query The filter and search criteria.
     * @param pageable The pagination information.
     * @param requesterId The ID of the user making the request.
     * @return A slice of Training entities.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if any of the specified teams do not exist.
     */
    Slice<Training> findTrainings(long institutionId, TrainingQuery query, Pageable pageable, long requesterId);

    /**
     * Retrieves a training by its ID within an institution
     * @param institutionId The ID of the institution.
     * @param trainingId The ID of the training.
     * @param requesterId The ID of the user making the request.
     * @return An Optional containing the Training if found, or empty if not found or not accessible.
     * @throws ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException if the institution does not exist.
     */
    Optional<Training> getTrainingById(long institutionId, long trainingId, long requesterId);
    
}
