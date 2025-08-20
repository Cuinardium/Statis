package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.Match;
import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.match.assignment.AssignmentRepository;
import ar.edu.itba.pf.statis.match.assignment.AssignmentStatus;
import ar.edu.itba.pf.statis.match.MatchRepository;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerAlreadyAssignedException;
import ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotTeamMemberException;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.match.exception.PastMatchModificationException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamService;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentServiceImpl implements AssignmentService {

    private final MatchRepository matchRepository;
    private final AssignmentRepository assignmentRepository;
    private final TeamService teamService;
    private final AccessControlService accessControlService;
    private final UserRepository userRepository;

    public AssignmentServiceImpl(
            MatchRepository matchRepository,
            AssignmentRepository assignmentRepository,
            TeamService teamService,
            AccessControlService accessControlService,
            UserRepository userRepository) {
        this.matchRepository = matchRepository;
        this.assignmentRepository = assignmentRepository;
        this.teamService = teamService;
        this.accessControlService = accessControlService;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Assignment assignPlayerToMatch(long institutionId, long teamId, long matchId, long playerId, long requesterId) {
        // Validate admin permissions
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Validate team access
        Team team = teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        // Get and validate match
        Match match = matchRepository.findByIdAndTeamId(matchId, teamId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        // Validate match is not in the past
        validateNotPastMatch(match);

        // Get and validate user
        User user = userRepository.findById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + playerId));

        // Check if user is a team member
        boolean isTeamMember = team.getMembers().stream()
                .anyMatch(member -> member.getUser().getId().equals(playerId));
        if (!isTeamMember) {
            throw new PlayerNotTeamMemberException(playerId, teamId);
        }

        // Check if player is already assigned
        if (assignmentRepository.existsByMatchIdAndUserId(matchId, playerId)) {
            throw new PlayerAlreadyAssignedException(playerId, matchId);
        }

        // Create and save assignment
        Assignment assignment = new Assignment(match, user);
        return assignmentRepository.save(assignment);
    }

    @Override
    @Transactional
    public void removePlayerFromMatch(long institutionId, long teamId, long matchId, long playerId, long requesterId) {
        // Validate admin permissions
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // Validate team access
        teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        // Get and validate match
        Match match = matchRepository.findByIdAndTeamId(matchId, teamId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        // Validate match is not in the past
        validateNotPastMatch(match);

        // Check if assignment exists
        if (!assignmentRepository.existsByMatchIdAndUserId(matchId, playerId)) {
            throw new IllegalArgumentException("Player is not assigned to this match");
        }

        // Remove assignment
        assignmentRepository.deleteByMatchIdAndUserId(matchId, playerId);
    }

    @Override
    public List<Assignment> getMatchPlayers(long institutionId, long teamId, long matchId, long requesterId) {
        // Validate team access
        teamService
                .getTeamById(institutionId, teamId, requesterId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));

        // Get and validate match
        matchRepository.findByIdAndTeamId(matchId, teamId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        // Return active assignments
        return assignmentRepository.findByMatchIdAndStatus(matchId, AssignmentStatus.ACTIVE);
    }

    private void validateNotPastMatch(Match match) {
        if (match.getDatetime().isBefore(LocalDateTime.now())) {
            throw new PastMatchModificationException(match.getId());
        }
    }
}