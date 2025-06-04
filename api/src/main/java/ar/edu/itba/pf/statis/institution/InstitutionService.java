package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.InstitutionDto;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import java.util.Optional;

/** InstitutionService */
public interface InstitutionService {

    Optional<InstitutionDto> getInstitutionById(long id);

    InstitutionDto createInstitution(CreateInstitutionRequest request, long creatorId)
            throws UserNotFoundException, AlreadyInInstitutionException;

    InstitutionDto updateInstitution(
            long institutionId, UpdateInstitutionRequest request, long requesterId)
            throws InstitutionNotFoundException, NotInstitutionAdminException;
}
