package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.InstitutionDto;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionMemberException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserRepository;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** InstitutionServiceImpl */
@Service
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionRepository institutionRepository;
    private final UserRepository userService;

    public InstitutionServiceImpl(
            InstitutionRepository institutionRepository, UserRepository userRepository) {
        this.institutionRepository = institutionRepository;
        this.userService = userRepository;
    }

    @Override
    public Optional<InstitutionDto> getInstitutionById(long id, long requesterId) {

        if (!isMember(requesterId, id)) {
            throw new NotInstitutionMemberException(id, requesterId);
        }

        return institutionRepository.findById(id).map(InstitutionDto::fromModel);
    }

    @Override
    @Transactional
    public InstitutionDto createInstitution(CreateInstitutionRequest request, long creatorId) {

        // Check if the user exists
        User creator = userService
                .findById(creatorId)
                .orElseThrow(() -> new UserNotFoundException(creatorId));

        // Only one institution per user
        if (institutionRepository.existsByMembersUserId(creatorId)) {
            throw new AlreadyInInstitutionException(creatorId);
        }

        // Create the institution
        Institution institution = new Institution(request.getName());
        institution = institutionRepository.save(institution);

        // Add the creator as an admin member
        institution.addMember(creator, InstitutionRole.ADMIN);
        institution = institutionRepository.save(institution);

        return InstitutionDto.fromModel(institution);
    }

    @Override
    public InstitutionDto updateInstitution(
            long institutionId, UpdateInstitutionRequest request, long requesterId) {
        // Fetch the institution
        Institution institution = institutionRepository
                .findById(institutionId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Check if the requester is an admin
        boolean isAdmin = institutionRepository.existsByIdAndMembersUserIdAndMembersRole(
                institutionId, requesterId, InstitutionRole.ADMIN);
        if (!isAdmin) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Update the institution's name
        institution.setName(request.getName());
        institution = institutionRepository.save(institution);

        return InstitutionDto.fromModel(institution);
    }
}
