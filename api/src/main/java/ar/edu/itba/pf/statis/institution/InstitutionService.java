package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;

import java.util.Optional;

/** InstitutionService */
public interface InstitutionService {

    /**
     * Retrieves an institution by its ID.
     *
     * @param institutionId The ID of the institution to retrieve.
     * @param requesterId The ID of the user making the request.
     * @return An Optional containing the Institution if found, or empty if not found.
     */
    Optional<Institution> getInstitutionById(long institutionId, long requesterId);

    /**
     * Creates a new institution.
     *
     * @param createInstitutionRequest The request object containing institution creation data.
     * @param requesterId The ID of the user creating the institution.
     * @return The created Institution entity.
     * @throws AlreadyInInstitutionException if the user is already in an institution.
     * @throws ar.edu.itba.pf.statis.user.exception.UserNotFoundException if the user does not
     *     exist.
     */
    Institution createInstitution(
            CreateInstitutionRequest createInstitutionRequest, long requesterId);

    /**
     * Updates an existing institution.
     *
     * @param institutionId The ID of the institution to update.
     * @param updateInstitutionRequest The request object containing updated institution data.
     * @param requesterId The ID of the user making the update request.
     * @return The updated Institution entity.
     * @throws InstitutionNotFoundException if the institution does not exist.
     * @throws NotInstitutionAdminException if the requester is not an admin of the institution.
     */
    Institution updateInstitution(
            long institutionId,
            UpdateInstitutionRequest updateInstitutionRequest,
            long requesterId);
}
