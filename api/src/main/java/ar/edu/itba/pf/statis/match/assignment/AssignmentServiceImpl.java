package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.MatchService;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignPlayerRequest;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentQuery;
import ar.edu.itba.pf.statis.match.assignment.exception.MaxAssignedPlayersExceededException;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerAlreadyAssignedException;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotTeamMemberException;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.team.membership.TeamMember;
import ar.edu.itba.pf.statis.team.membership.TeamMemberService;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignmentServiceImpl implements AssignmentService {

    private static final long MAX_ASSIGNMENTS = 16; // Handball max

    private final AssignmentRepository assignmentRepository;

    private final TeamService teamService;
    private final TeamMemberService teamMemberService;
    private final AccessControlService accessControlService;
    private final UserService userService;
    private final MatchService matchService;

    public AssignmentServiceImpl(
            AssignmentRepository assignmentRepository,
            TeamService teamService,
            TeamMemberService teamMemberService,
            AccessControlService accessControlService,
            UserService userService,
            MatchService matchService) {
        this.assignmentRepository = assignmentRepository;
        this.teamService = teamService;
        this.teamMemberService = teamMemberService;
        this.accessControlService = accessControlService;
        this.userService = userService;
        this.matchService = matchService;
    }

    @Override
    @Transactional
    public Assignment assignPlayerToMatch(
            long institutionId,
            long teamId,
            long matchId,
            AssignPlayerRequest request,
            long requesterId) {

        long playerId = request.getPlayerId();

        // Validate team access
        teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        // Validate admin permissions
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Get and validate match
        Match match = matchService
                .getMatchById(institutionId, teamId, matchId, requesterId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        // validateNotPastMatch(match);

        // Check if user is a team member
        TeamMember membership = teamMemberService
                .getTeamMember(institutionId, teamId, playerId, requesterId)
                .orElseThrow(() -> new PlayerNotTeamMemberException(playerId, teamId));

        // Check if player is already assigned
        if (assignmentRepository.existsByMatchIdAndUserId(matchId, playerId)) {
            throw new PlayerAlreadyAssignedException(playerId, matchId);
        }

        // Check max assigned players for handball
        long currentAssigned = assignmentRepository.countByMatchId(matchId);
        if (currentAssigned >= MAX_ASSIGNMENTS) {
            throw new MaxAssignedPlayersExceededException(
                    matchId, currentAssigned, MAX_ASSIGNMENTS);
        }

        User player = userService
                .getUserById(playerId, requesterId)
                .orElseThrow(() -> UserNotFoundException.byId(playerId));

        // Create and save assignment
        AssignmentId id = new AssignmentId();
        id.setMatchId(matchId);
        id.setUserId(playerId);

        Assignment assignment = new Assignment();
        assignment.setMatch(match);
        assignment.setUser(player);
        assignment.setId(id);
        assignment.setTeamRole(membership.getTeamRole());
        assignment.setShirtNumber(membership.getShirtNumber());

        return assignmentRepository.save(assignment);
    }

    @Override
    @Transactional
    public void removePlayerFromMatch(
            long institutionId, long teamId, long matchId, long playerId, long requesterId) {

        // Validate team access
        teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        // Validate admin permissions
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Get and validate match
        matchService
                .getMatchById(institutionId, teamId, matchId, requesterId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        // Check if assignment exists
        if (!assignmentRepository.existsByMatchIdAndUserId(matchId, playerId)) {
            throw new PlayerNotAssignedException(playerId, matchId);
        }

        // Remove assignment
        assignmentRepository.deleteByMatchIdAndUserId(matchId, playerId);
    }

    @Override
    public Slice<Assignment> getMatchPlayers(
            long institutionId,
            long teamId,
            long matchId,
            AssignmentQuery query,
            Pageable pageable,
            long requesterId) {
        // Validate team access
        teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        // Get and validate match
        matchService
                .getMatchById(institutionId, teamId, matchId, requesterId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        // Filtering
        Specification<Assignment> spec = Specification.where(AssignmentSpecifications.hasTeamId(teamId))
                .and(AssignmentSpecifications.hasMatchId(matchId));

        if (query.getUserId() != null) {
            long userId = query.getUserId();
            spec = spec.and(AssignmentSpecifications.hasUserId(userId));
        }

        // Return all assignments with pagination
        return assignmentRepository.findAll(spec, pageable);
    }
}
