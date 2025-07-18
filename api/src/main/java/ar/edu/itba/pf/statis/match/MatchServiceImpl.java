package ar.edu.itba.pf.statis.match;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.UpdateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.MatchQuery;
import ar.edu.itba.pf.statis.match.exception.MatchNotFoundException;
import ar.edu.itba.pf.statis.match.exception.PastMatchModificationException;
import ar.edu.itba.pf.statis.team.Team;
import ar.edu.itba.pf.statis.team.TeamRepository;
import ar.edu.itba.pf.statis.team.exception.TeamNotFoundException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final AccessControlService accessControlService;

    public MatchServiceImpl(
            MatchRepository matchRepository,
            TeamRepository teamRepository,
            AccessControlService accessControlService) {
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.accessControlService = accessControlService;
    }

    @Override
    @Transactional
    public Match createMatch(long institutionId, long teamId, CreateMatchRequest createMatchRequest, long requesterId) {
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        Team team = getTeamForInstitution(institutionId, teamId);

        Match match = new Match(
                createMatchRequest.getOpponent(),
                createMatchRequest.getDatetime(),
                createMatchRequest.getLocation(),
                team);

        return matchRepository.save(match);
    }

    @Override
    public Match getMatchById(long institutionId, long teamId, long matchId, long requesterId) {
        validateMatchAccess(institutionId, teamId, requesterId);

        return matchRepository.findByIdAndTeamId(matchId, teamId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));
    }

    @Override
    public Slice<Match> findMatches(long institutionId, long teamId, MatchQuery query, Pageable pageable, long requesterId) {
        validateMatchAccess(institutionId, teamId, requesterId);

        Specification<Match> spec = MatchSpecifications.hasTeamId(teamId);
        if (query != null && query.getDate() != null) {
            spec = spec.and(MatchSpecifications.hasDate(query.getDate()));
        }

        return matchRepository.findAll(spec, pageable);
    }

    @Override
    @Transactional
    public Match updateMatch(long institutionId, long teamId, long matchId, UpdateMatchRequest updateMatchRequest, long requesterId) {
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        Match match = matchRepository.findByIdAndTeamId(matchId, teamId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        validateNotPastMatch(match);

        match.setOpponent(updateMatchRequest.getOpponent());
        match.setDatetime(updateMatchRequest.getDatetime());
        match.setLocation(updateMatchRequest.getLocation());

        return matchRepository.save(match);
    }

    @Override
    @Transactional
    public void deleteMatch(long institutionId, long teamId, long matchId, long requesterId) {
        if (!accessControlService.isAdmin(requesterId, institutionId)) {
            throw new NotInstitutionAdminException(institutionId, requesterId);
        }

        Match match = matchRepository.findByIdAndTeamId(matchId, teamId)
                .orElseThrow(() -> new MatchNotFoundException(matchId, teamId));

        validateNotPastMatch(match);

        matchRepository.delete(match);
    }

    private void validateMatchAccess(long institutionId, long teamId, long requesterId) {
        Team team = getTeamForInstitution(institutionId, teamId);

        boolean isInstitutionAdmin = accessControlService.isAdmin(requesterId, institutionId);
        boolean isTeamMember = accessControlService.isTeamMember(requesterId, teamId);

        if (!isInstitutionAdmin && !isTeamMember) {
            throw new InstitutionNotFoundException(institutionId);
        }
    }

    private Team getTeamForInstitution(long institutionId, long teamId) {
        return teamRepository.findById(teamId)
                .filter(team -> team.getInstitution().getId() == institutionId)
                .orElseThrow(() -> new TeamNotFoundException(teamId, institutionId));
    }

    private void validateNotPastMatch(Match match) {
        if (match.getDatetime().isBefore(LocalDateTime.now())) {
            throw new PastMatchModificationException(match.getId());
        }
    }
}
