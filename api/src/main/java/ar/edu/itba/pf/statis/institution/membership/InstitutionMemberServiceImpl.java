package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionRepository;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.ForbiddenMemberDeleteException;
import ar.edu.itba.pf.statis.institution.exception.ForbiddenRoleUpdateException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class InstitutionMemberServiceImpl implements InstitutionMemberService {

    private final InstitutionMemberRepository institutionMemberRepository;
    private final InstitutionRepository institutionRepository;
    private final UserService userService;

    public InstitutionMemberServiceImpl(
            InstitutionMemberRepository institutionMemberRepository,
            InstitutionRepository institutionRepository,
            UserService userService) {
        this.institutionMemberRepository = institutionMemberRepository;
        this.institutionRepository = institutionRepository;
        this.userService = userService;
    }

    @Override
    public boolean isAdmin(long userId, long institutionId) {
        return institutionMemberRepository.existsByInstitutionIdAndUserIdAndRoleIn(
                institutionId, userId, List.of(InstitutionRole.CREATOR, InstitutionRole.ADMIN));
    }

    @Override
    public boolean isMember(long userId, long institutionId) {
        return institutionMemberRepository.existsByUserIdAndInstitutionId(userId, institutionId);
    }

    @Override
    public boolean isCreator(long userId, long institutionId) {
        return institutionMemberRepository.existsByInstitutionIdAndUserIdAndRole(
                institutionId, userId, InstitutionRole.CREATOR);
    }

    @Override
    public boolean isInAnInstitution(long userId) {
        return institutionMemberRepository.existsByUserId(userId);
    }

    @Transactional
    @Override
    public void addMember(long institutionId, long userId, InstitutionRole role) {
        Institution institution = institutionRepository
                .findById(institutionId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        User user = userService
                .getUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (isInAnInstitution(userId)) {
            throw new AlreadyInInstitutionException(userId);
        }
        if (isMember(userId, institutionId)) {
            throw new AlreadyInInstitutionException(userId, institutionId);
        }

        InstitutionMemberId id = new InstitutionMemberId();
        id.setInstitutionId(institutionId);
        id.setUserId(userId);

        InstitutionMember member = new InstitutionMember();
        member.setId(id);
        member.setInstitution(institution);
        member.setUser(user);
        member.setRole(role);

        institutionMemberRepository.save(member);
    }

    @Override
    public Slice<InstitutionMember> getMembers(
            long institutionId, long requesterId, Pageable pageable) {
        if (!isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        return institutionMemberRepository.findAllByInstitutionId(institutionId, pageable);
    }

    @Override
    public Optional<InstitutionMember> getMember(
            long institutionId, long userId, long requesterId) {
        if (!isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        return institutionMemberRepository.findByInstitutionIdAndUserId(institutionId, userId);
    }

    @Override
    @Transactional
    public InstitutionMember updateMember(
            long institutionId,
            long userId,
            UpdateInstitutionMemberRequest request,
            long requesterId) {

        InstitutionMember member = getMember(institutionId, userId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Admin and creator can upgrade to admin
        // Only creator can downgrade to member
        // No one can change role to creator or downgrade creator
        if (!isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, userId);
        }

        InstitutionRole currentRole = member.getRole();
        InstitutionRole newRole = request.getRole();

        // No new creators
        if (newRole == InstitutionRole.CREATOR && currentRole != InstitutionRole.CREATOR) {
            throw new ForbiddenRoleUpdateException(requesterId, userId, currentRole, newRole);
        }

        // Cannot downgrade creator to member or admin
        if (currentRole == InstitutionRole.CREATOR
                && (newRole == InstitutionRole.MEMBER || newRole == InstitutionRole.ADMIN)) {
            throw new ForbiddenRoleUpdateException(requesterId, userId, currentRole, newRole);
        }

        // Only creator can downgrade admin to member
        if (currentRole == InstitutionRole.ADMIN
                && newRole == InstitutionRole.MEMBER
                && !isCreator(requesterId, institutionId)) {

            throw new ForbiddenRoleUpdateException(requesterId, userId, currentRole, newRole);
        }

        // Admins can upgrade members to admin, and we already checked that
        member.setRole(newRole);
        return institutionMemberRepository.save(member);
    }

    @Override
    @Transactional
    public void deleteMember(long institutionId, long userId, long requesterId) {
        if (!isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        if (!isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, userId);
        }

        InstitutionMember member = institutionMemberRepository
                .findByInstitutionIdAndUserId(institutionId, userId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Creator cannot be deleted
        InstitutionRole role = member.getRole();
        if (role == InstitutionRole.CREATOR) {
            throw new ForbiddenMemberDeleteException(userId, requesterId, role);
        }

        // Only creator can kick admin
        if (role == InstitutionRole.ADMIN && !isCreator(requesterId, institutionId)) {
            throw new ForbiddenMemberDeleteException(userId, requesterId, role);
        }

        institutionMemberRepository.delete(member);
    }
}
