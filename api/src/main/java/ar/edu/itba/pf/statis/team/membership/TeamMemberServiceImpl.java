package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;
import ar.edu.itba.pf.statis.team.membership.exception.UserAlreadyInTeamException;
import ar.edu.itba.pf.statis.team.membership.exception.UserIsNotMemberException;
import ar.edu.itba.pf.statis.team.membership.events.UserRemovedFromTeamEvent;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** TeamMemberServiceImpl */
@Service
public class TeamMemberServiceImpl implements TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;

    private final AccessControlService accessControlService;
    private final TeamService teamService;
    private final UserService userService;
    private final ApplicationEventPublisher eventPublisher;

    public TeamMemberServiceImpl(
            TeamMemberRepository teamMemberRepository,
            TeamService teamService,
            UserService userService,
            AccessControlService accessControlService,
            ApplicationEventPublisher eventPublisher) {
        this.teamMemberRepository = teamMemberRepository;
        this.accessControlService = accessControlService;
        this.teamService = teamService;
        this.userService = userService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Slice<TeamMember> getTeamMembers(
            long institutionId, long teamId, Pageable pageable, long requesterId) {

        Team team = teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        return teamMemberRepository.findAllByTeamId(team.getId(), pageable);
    }

    @Override
    @Transactional
    public TeamMember addTeamMember(
            long institutionId, long teamId, CreateTeamMemberRequest createTeamMemberRequest, long requesterId) {

        Team team = teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        User user = userService
                .getUserById(createTeamMemberRequest.getUserId(), requesterId)
                .orElseThrow(() -> UserNotFoundException.byId(createTeamMemberRequest.getUserId()));

        if (accessControlService.isAdmin(user.getId(), institutionId)) {
            throw new UserIsNotMemberException(user.getId(), institutionId);
        }

        if (teamMemberRepository.existsByTeamIdAndUserId(team.getId(), user.getId())) {
            throw new UserAlreadyInTeamException(user.getId(), team.getId());
        }

        TeamMemberId teamMemberId = new TeamMemberId();
        teamMemberId.setUserId(user.getId());
        teamMemberId.setTeamId(team.getId());

        TeamMember member = new TeamMember();
        member.setTeam(team);
        member.setUser(user);
        member.setId(teamMemberId);
        member.setShirtNumber(createTeamMemberRequest.getShirtNumber());
        member.setTeamRole(createTeamMemberRequest.getRole());

        return teamMemberRepository.save(member);
    }

    @Override
    public Optional<TeamMember> getTeamMember(
            long institutionId, long teamId, long memberId, long requesterId) {
        if (!accessControlService.isMember(requesterId, institutionId)) {
            return Optional.empty();
        }

        return teamMemberRepository
                .findByTeamIdAndUserId(teamId, memberId)
                .filter(
                        teamMember -> teamMember.getTeam().getInstitution().getId() == institutionId);
    }

    private TeamMember getTeamMemberForId (long institutionId, long teamId, long memberId, long requesterId) {
        Team team = teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        return teamMemberRepository
                .findByTeamIdAndUserId(team.getId(), memberId)
                .orElseThrow(() -> new NotTeamMemberException(memberId, teamId));
    }

    @Override
    @Transactional
    public TeamMember updateTeamMember(
            long institutionId,
            long teamId,
            long memberId,
            UpdateTeamMemberRequest request,
            long requesterId) {

        TeamMember teamMember = getTeamMemberForId(institutionId, teamId, memberId, requesterId);
        teamMember.setShirtNumber(request.getShirtNumber());
        return teamMemberRepository.save(teamMember);
    }

    @Override
    @Transactional
    public void deleteTeamMember(
            long institutionId, long teamId, long memberId, long requesterId) {
        TeamMember teamMember = getTeamMemberForId(institutionId, teamId, memberId, requesterId);
        teamMemberRepository.delete(teamMember);
        
        // Publish event for training absence cleanup
        eventPublisher.publishEvent(new UserRemovedFromTeamEvent(this, memberId, teamId, institutionId));
    }
}
