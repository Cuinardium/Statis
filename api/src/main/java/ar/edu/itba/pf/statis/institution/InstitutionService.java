package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.InstitutionDto;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;

import java.util.Optional;

/** InstitutionService */
public interface InstitutionService {

    Optional<InstitutionDto> getInstitutionById(long id, long requesterId);

    InstitutionDto createInstitution(CreateInstitutionRequest request, long creatorId);

    InstitutionDto updateInstitution(
            long institutionId, UpdateInstitutionRequest request, long requesterId);
}
