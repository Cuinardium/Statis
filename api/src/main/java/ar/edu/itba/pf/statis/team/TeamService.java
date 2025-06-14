package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.dto.TeamQuery;
import ar.edu.itba.pf.statis.team.dto.UpdateTeamRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import java.util.Optional;

/** TeamService */
public interface TeamService {

    Team createTeam(CreateTeamRequest request, long institutionId, long creatorId);

    Slice<Team> findTeamsByInstitution(
            long institutionId, long requesterId, TeamQuery query, Pageable pageable);

    Optional<Team> getTeamById(long id, long institutionId, long requesterId);

    Team updateTeam(long id, long institutionId, long currentUserId, UpdateTeamRequest request);

    void deleteTeam(long id, long institutionId, long currentUserId);
}
