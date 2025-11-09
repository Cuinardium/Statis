package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.ForbiddenMemberDeleteException;
import ar.edu.itba.pf.statis.institution.exception.ForbiddenRoleUpdateException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.exception.UserInTeamException;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;
import ar.edu.itba.pf.statis.institution.membership.events.UserAddedToInstitutionEvent;
import ar.edu.itba.pf.statis.institution.membership.events.UserRemovedFromInstitutionEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class InstitutionMemberServiceImpl implements InstitutionMemberService {

    private final InstitutionMemberRepository institutionMemberRepository;

    private final AccessControlService accessControlService;

    private final ApplicationEventPublisher eventPublisher;

    public InstitutionMemberServiceImpl(
            InstitutionMemberRepository institutionMemberRepository,
            AccessControlService accessControlService,
            ApplicationEventPublisher eventPublisher) {
        this.institutionMemberRepository = institutionMemberRepository;
        this.accessControlService = accessControlService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    @Override
    public void addMember(Institution institution, User user, InstitutionRole role) {
        long userId = user.getId();
        long institutionId = institution.getId();

        if (accessControlService.isMember(userId, institutionId)) {
            throw new AlreadyInInstitutionException(userId, institutionId);
        }

        if (accessControlService.isInAnInstitution(userId)) {
            throw new AlreadyInInstitutionException(userId);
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

        // Publish event to notify other services that a user has been added to an institution
        eventPublisher.publishEvent(new UserAddedToInstitutionEvent(this, userId, institutionId));
    }

    @Override
    public Slice<InstitutionMember> getMembers(
            long institutionId, Pageable pageable, long requesterId) {
        if (!accessControlService.isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        return institutionMemberRepository.findAllByInstitutionId(institutionId, pageable);
    }

    @Override
    public Optional<InstitutionMember> getMember(
            long institutionId, long userId, long requesterId) {
        if (!accessControlService.isMember(requesterId, institutionId)) {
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

        InstitutionMember member =
                getMember(institutionId, userId, requesterId)
                        .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Admin and creator can upgrade to admin
        // Only creator can downgrade to member
        // No one can change role to creator or downgrade creator
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, userId);
        }

        InstitutionRole currentRole = member.getRole();
        InstitutionRole newRole = request.getRole();

        if (currentRole.equals(newRole)) {
            return member;
        }

        // No new creators
        if (newRole == InstitutionRole.CREATOR) {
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
                && !accessControlService.isCreator(requesterId, institutionId)) {

            throw new ForbiddenRoleUpdateException(requesterId, userId, currentRole, newRole);
        }

        // If user is in team, they cannot be admin
        if (newRole == InstitutionRole.ADMIN && accessControlService.isInATeam(userId)) {
            throw new UserInTeamException(userId);
        }

        // Admins can upgrade members to admin, and we already checked that
        member.setRole(newRole);
        return institutionMemberRepository.save(member);
    }

    @Override
    @Transactional
    public void deleteMember(long institutionId, long userId, long requesterId) {
        if (!accessControlService.isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, userId);
        }

        InstitutionMember member =
                institutionMemberRepository
                        .findByInstitutionIdAndUserId(institutionId, userId)
                        .orElseThrow(() -> UserNotFoundException.byId(userId));

        // Creator cannot be deleted
        InstitutionRole role = member.getRole();
        if (role == InstitutionRole.CREATOR) {
            throw new ForbiddenMemberDeleteException(userId, requesterId, role);
        }

        // Only creator can kick admin
        if (role == InstitutionRole.ADMIN && !accessControlService.isCreator(requesterId, institutionId)) {
            throw new ForbiddenMemberDeleteException(userId, requesterId, role);
        }

        // Member is in a team and cannot be deleted
        if (accessControlService.isInATeam(userId)) {
            throw new UserInTeamException(userId);
        }

        institutionMemberRepository.delete(member);
        
        // Publish event to notify other services
        eventPublisher.publishEvent(new UserRemovedFromInstitutionEvent(this, userId, institutionId));
    }
}
