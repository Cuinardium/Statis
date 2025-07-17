package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** InstitutionServiceImpl */
@Service
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionRepository institutionRepository;

    private final AccessControlService accessControlService;
    private final InstitutionMemberService institutionMemberService;
    private final UserService userService;

    public InstitutionServiceImpl(
            InstitutionRepository institutionRepository,
            UserService userService,
            AccessControlService accessControlService,
            InstitutionMemberService institutionMemberService) {
        this.institutionRepository = institutionRepository;
        this.accessControlService = accessControlService;
        this.institutionMemberService = institutionMemberService;
        this.userService = userService;
    }

    @Override
    public Optional<Institution> getInstitutionById(long institutionId, long requesterId) {
        if (!accessControlService.isMember(requesterId, institutionId)) {
            return Optional.empty();
        }
        return institutionRepository.findById(institutionId);
    }

    @Override
    @Transactional
    public Institution createInstitution(CreateInstitutionRequest createInstitutionRequest, long requesterId) {
        User creator =
                userService
                        .getUserById(requesterId, requesterId)
                        .orElseThrow(() -> UserNotFoundException.byId(requesterId));

        // Only one institution per user
        if (accessControlService.isInAnInstitution(requesterId)) {
            throw new AlreadyInInstitutionException(requesterId);
        }

        // Create the institution
        Institution institution = new Institution(createInstitutionRequest.getName());
        institution = institutionRepository.save(institution);

        // Add the creator as an admin member
        institutionMemberService.addMember(institution, creator, InstitutionRole.CREATOR);

        return institution;
    }

    @Override
    @Transactional
    public Institution updateInstitution(long institutionId, UpdateInstitutionRequest updateInstitutionRequest, long requesterId) {
        // Fetch the institution
        Institution institution =
                getInstitutionById(institutionId, requesterId)
                        .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Check if the requester is an admin
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Update the institution's name
        institution.setName(updateInstitutionRequest.getName());
        institution = institutionRepository.save(institution);

        return institution;
    }
}
