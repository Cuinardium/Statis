package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.exception.NotTeamMemberException;
import ar.edu.itba.pf.statis.team.membership.exception.UserAlreadyInTeamException;
import ar.edu.itba.pf.statis.team.membership.exception.UserIsAdminException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** TeamMemberServiceImpl */
@Service
public class TeamMemberServiceImpl implements TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;

    private final InstitutionMemberService institutionMemberService;
    private final TeamService teamService;
    private final UserService userService;

    public TeamMemberServiceImpl(
            TeamMemberRepository teamMemberRepository,
            TeamService teamService,
            InstitutionMemberService institutionMemberService,
            UserService userService) {
        this.teamMemberRepository = teamMemberRepository;
        this.institutionMemberService = institutionMemberService;
        this.teamService = teamService;
        this.userService = userService;
    }

    @Override
    public Slice<TeamMember> getTeamMembers(
            long requesterId, long institutionId, long teamId, Pageable pageable) {

        Team team =
                teamService
                        .getTeamById(teamId, institutionId, requesterId)
                        .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        return teamMemberRepository.findAllByTeamId(team.getId(), pageable);
    }

    @Override
    @Transactional
    public TeamMember addTeamMember(
            long creatorId, long institutionId, long teamId, CreateTeamMemberRequest request) {

        Team team =
                teamService
                        .getTeamById(teamId, institutionId, creatorId)
                        .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        if (!institutionMemberService.isAdmin(creatorId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, creatorId);
        }

        User user =
                userService
                        .getUserById(request.getUserId(), creatorId)
                        .orElseThrow(() -> UserNotFoundException.byId(request.getUserId()));

        if (institutionMemberService.isAdmin(user.getId(), institutionId)) {
            throw new UserIsAdminException(user.getId(), institutionId);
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
        member.setShirtNumber(request.getShirtNumber());
        member.setTeamRole(request.getRole());

        return teamMemberRepository.save(member);
    }

    @Override
    public Optional<TeamMember> getTeamMember(
            long requesterId, long institutionId, long teamId, long memberId) {
        if (!institutionMemberService.isMember(requesterId, institutionId)) {
            return Optional.empty();
        }

        return teamMemberRepository
                .findByTeamIdAndUserId(teamId, memberId)
                .filter(
                        teamMember ->
                                teamMember.getTeam().getInstitution().getId() == institutionId);
    }

    @Override
    @Transactional
    public TeamMember updateTeamMember(
            long currentUserId,
            long institutionId,
            long teamId,
            long memberId,
            UpdateTeamMemberRequest request) {

        Team team =
                teamService
                        .getTeamById(teamId, institutionId, currentUserId)
                        .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));


        if (!institutionMemberService.isAdmin(currentUserId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, currentUserId);
        }

        TeamMember teamMember =
                teamMemberRepository
                        .findByTeamIdAndUserId(team.getId(), memberId)
                        .orElseThrow(() -> new NotTeamMemberException(memberId, teamId));

        teamMember.setShirtNumber(request.getShirtNumber());

        return teamMemberRepository.save(teamMember);
    }

	@Override
    @Transactional
	public void deleteTeamMember(long currentUserId, long institutionId, long teamId, long memberId) {
        Team team =
                teamService
                        .getTeamById(teamId, institutionId, currentUserId)
                        .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));


        if (!institutionMemberService.isAdmin(currentUserId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, currentUserId);
        }

        TeamMember teamMember =
                teamMemberRepository
                        .findByTeamIdAndUserId(team.getId(), memberId)
                        .orElseThrow(() -> new NotTeamMemberException(memberId, teamId));


        teamMemberRepository.delete(teamMember);
	}


}
