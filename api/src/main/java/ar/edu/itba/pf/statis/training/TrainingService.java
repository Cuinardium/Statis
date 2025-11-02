
package ar.edu.itba.pf.statis.training;

import ar.edu.itba.pf.statis.training.dto.CreateTrainingTemplateRequest;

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
    
}
