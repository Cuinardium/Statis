package ar.edu.itba.pf.statis.match;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MatchRepository
        extends JpaRepository<Match, Long>, JpaSpecificationExecutor<Match> {

    Optional<Match> findByIdAndTeamId(long matchId, long teamId);
}
