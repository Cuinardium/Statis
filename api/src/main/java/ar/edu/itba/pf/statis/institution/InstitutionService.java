package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;

import java.util.Optional;

/** InstitutionService */
public interface InstitutionService {

    Optional<Institution> getInstitutionById(long id, long requesterId);

    Institution createInstitution(CreateInstitutionRequest request, long creatorId);

    Institution updateInstitution(
            long institutionId, UpdateInstitutionRequest request, long requesterId);
}
