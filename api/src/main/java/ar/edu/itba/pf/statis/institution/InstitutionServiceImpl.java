package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionMemberException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** InstitutionServiceImpl */
@Service
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionRepository institutionRepository;

    private final InstitutionMemberService institutionMemberService;

    public InstitutionServiceImpl(
            InstitutionRepository institutionRepository,
            InstitutionMemberService institutionMemberService) {
        this.institutionRepository = institutionRepository;
        this.institutionMemberService = institutionMemberService;
    }

    @Override
    public Optional<Institution> getInstitutionById(long id, long requesterId) {

        if (!institutionMemberService.isMember(requesterId, id)) {
            throw new NotInstitutionMemberException(id, requesterId);
        }

        return institutionRepository.findById(id);
    }

    @Override
    @Transactional
    public Institution createInstitution(CreateInstitutionRequest request, long creatorId) {

        // Only one institution per user
        if (institutionMemberService.isInAnInstitution(creatorId)) {
            throw new AlreadyInInstitutionException(creatorId);
        }

        // Create the institution
        Institution institution = new Institution(request.getName());
        institution = institutionRepository.save(institution);

        // Add the creator as an admin member
        institutionMemberService.addMember(institution.getId(), creatorId, InstitutionRole.CREATOR);

        return institution;
    }

    @Override
    @Transactional
    public Institution updateInstitution(
            long institutionId, UpdateInstitutionRequest request, long requesterId) {
        // Fetch the institution
        Institution institution = institutionRepository
                .findById(institutionId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Check if the requester is an admin
        if (!institutionMemberService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Update the institution's name
        institution.setName(request.getName());
        institution = institutionRepository.save(institution);

        return institution;
    }
}
