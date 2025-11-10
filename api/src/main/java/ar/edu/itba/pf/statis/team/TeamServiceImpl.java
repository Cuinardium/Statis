package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.Institution;
import ar.edu.itba.pf.statis.institution.InstitutionService;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.dto.TeamQuery;
import ar.edu.itba.pf.statis.team.dto.UpdateTeamRequest;
import ar.edu.itba.pf.statis.team.exception.TeamAlreadyExistsException;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;
import ar.edu.itba.pf.statis.user.exception.NotUserException;
import ar.edu.itba.pf.statis.training.TrainingTemplateRepository;
import ar.edu.itba.pf.statis.training.TrainingTemplate;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.List;
import java.util.Set;

/** TeamServiceImpl */
@Service
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final TrainingTemplateRepository trainingTemplateRepository;

    private final InstitutionService institutionService;
    private final AccessControlService accessControlService;

    public TeamServiceImpl(
            TeamRepository teamRepository,
            InstitutionService institutionService,
            AccessControlService accessControlService,
            TrainingTemplateRepository trainingTemplateRepository) {
        this.teamRepository = teamRepository;
        this.institutionService = institutionService;
        this.accessControlService = accessControlService;
        this.trainingTemplateRepository = trainingTemplateRepository;
    }

    @Override
    @Transactional
    public Team createTeam(
            long institutionId, CreateTeamRequest createTeamRequest, long requesterId) {
        Institution institution = institutionService
                .getInstitutionById(institutionId, requesterId)
                .orElseThrow(() -> new InstitutionNotFoundException(institutionId));

        // Check if the requester is an admin of the institution
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        // No duplicate names in the same institution
        String name = createTeamRequest.getName();
        if (teamRepository.existsByNameAndInstitutionId(name, institutionId)) {
            throw new TeamAlreadyExistsException(name, institutionId);
        }

        Team team = new Team(name, institution);
        team = teamRepository.save(team);

        return team;
    }

    @Override
    public Slice<Team> findTeams(
            long institutionId, TeamQuery query, Pageable pageable, long requesterId) {
        if (!accessControlService.isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        Specification<Team> spec = Specification.where(TeamSpecifications.hasInstitutionId(institutionId));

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
    public Optional<Team> getTeamById(long institutionId, long teamId, long requesterId) {
        if (!accessControlService.isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        return teamRepository
                .findById(teamId)
                .filter((team) -> team.getInstitution().getId() == institutionId);
    }

    private Team getTeamForId(long institutionId, long teamId, long requesterId) {
        // Check if the requester is a member of the institution
        if (!accessControlService.isMember(requesterId, institutionId)) {
            throw new InstitutionNotFoundException(institutionId);
        }

        // Check if the requester is an admin of the institution
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        return teamRepository
                .findById(teamId)
                .filter(t -> t.getInstitution().getId() == institutionId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));
    }

    @Override
    @Transactional
    public Team updateTeam(
            long institutionId,
            long teamId,
            UpdateTeamRequest updateTeamRequest,
            long requesterId) {

        Team team = getTeamForId(institutionId, teamId, requesterId);
        String name = updateTeamRequest.getName();

        if (!name.equals(team.getName())
                && teamRepository.existsByNameAndInstitutionId(name, institutionId)) {
            throw new TeamAlreadyExistsException(name, institutionId);
        }

        team.setName(name);
        return teamRepository.save(team);
    }


    @Override
    @Transactional
    public void deleteTeam(long institutionId, long teamId, long requesterId) {
        // Fetch templates associated with the team
        List<TrainingTemplate> templates = trainingTemplateRepository.findByTeams_Id(teamId);

        Team team = getTeamForId(institutionId, teamId, requesterId);

        teamRepository.delete(team);

        for (TrainingTemplate template : templates) {
            Set<Team> teams = template.getTeams();

            // see if team is the only team
            if (teams.size() == 1 && teams.iterator().next().getId().equals(teamId)) {
                trainingTemplateRepository.delete(template);
            }
        }
    }

}
