package ar.edu.itba.pf.statis.match.assignment;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssignmentRepository
        extends JpaRepository<Assignment, AssignmentId>, JpaSpecificationExecutor<Assignment> {

    Optional<Assignment> findByMatchIdAndUserId(Long matchId, Long userId);

    boolean existsByMatchIdAndUserId(Long matchId, Long userId);

    void deleteByMatchIdAndUserId(Long matchId, Long userId);

    Slice<Assignment> findByMatchId(Long matchId, Pageable pageable);

    long countByMatchId(Long matchId);
}
