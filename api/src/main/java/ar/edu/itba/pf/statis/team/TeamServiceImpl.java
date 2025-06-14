package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.institution.membership.InstitutionMemberService;
import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.dto.TeamQuery;
import ar.edu.itba.pf.statis.team.dto.UpdateTeamRequest;
import ar.edu.itba.pf.statis.team.exception.TeamAlreadyExistsException;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.user.exception.NotUserException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** TeamServiceImpl */
@Service
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;

    private final InstitutionService institutionService;
    private final InstitutionMemberService institutionMemberService;

    public TeamServiceImpl(
            TeamRepository teamRepository,
            InstitutionMemberService institutionMemberService,
            InstitutionService institutionService) {
        this.teamRepository = teamRepository;
        this.institutionService = institutionService;
        this.institutionMemberService = institutionMemberService;
    }

    @Override
    @Transactional
    public Team createTeam(CreateTeamRequest request, long institutionId, long creatorId) {

        Institution institution =
                institutionService
                        .getInstitutionById(institutionId, creatorId)
                        .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Check if the creator is an admin of the institution
        if (!institutionMemberService.isAdmin(creatorId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, creatorId);
        }

        // No duplicate names in the same institution
        String name = request.getName();
        if (teamRepository.existsByNameAndInstitutionId(name, institutionId)) {
            throw new TeamAlreadyExistsException(name, institutionId);
        }

        Team team = new Team(name, institution);
        team = teamRepository.save(team);

        return team;
    }

    @Override
    public Slice<Team> findTeamsByInstitution(
            long institutionId, long requesterId, TeamQuery query, Pageable pageable) {

        if (!institutionMemberService.isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        Specification<Team> spec =
                Specification.where(TeamSpecifications.hasInstitutionId(institutionId));

        if (query.getUserId() != null) {
            long userId = query.getUserId();
            if (userId != requesterId) {
                throw new NotUserException(requesterId, userId);
            }

            spec = spec.and(TeamSpecifications.hasMemberUserId(userId));
        }

        return teamRepository.findAll(spec, pageable);
    }

    @Override
    public Optional<Team> getTeamById(long id, long institutionId, long requesterId) {
        if (!institutionMemberService.isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        return teamRepository
                .findById(id)
                .filter((team) -> team.getInstitution().getId() == institutionId);
    }

    @Override
    @Transactional
    public Team updateTeam(
            long id, long institutionId, long currentUserId, UpdateTeamRequest request) {

        // Check if the current user is a member of the institution
        if (!institutionMemberService.isMember(currentUserId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        // Check if the current user is an admin of the institution
        if (!institutionMemberService.isAdmin(currentUserId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, currentUserId);
        }

        Team team =
                teamRepository
                        .findById(id)
                        .filter(t -> t.getInstitution().getId() == institutionId)
                        .orElseThrow(() -> new TeamNotFoundException(id, institutionId));

        // Update team name if provided
        if (request.getName() != null) {
            String name = request.getName();
            if (teamRepository.existsByNameAndInstitutionId(name, institutionId)) {
                throw new TeamAlreadyExistsException(name, institutionId);
            }
            team.setName(name);
        }

        return teamRepository.save(team);
    }

    @Override
    public void deleteTeam(long id, long institutionId, long currentUserId) {
        // Check if the current user is a member of the institution
        if (!institutionMemberService.isMember(currentUserId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        // Check if the current user is an admin of the institution
        if (!institutionMemberService.isAdmin(currentUserId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, currentUserId);
        }

        Team team =
                teamRepository
                        .findById(id)
                        .filter(t -> t.getInstitution().getId() == institutionId)
                        .orElseThrow(() -> new TeamNotFoundException(id, institutionId));

        teamRepository.delete(team);
    }
}
