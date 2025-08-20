package ar.edu.itba.pf.statis.match.assignment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, AssignmentId> {

    List<Assignment> findByMatchId(Long matchId);

    Optional<Assignment> findByMatchIdAndUserId(Long matchId, Long userId);

    boolean existsByMatchIdAndUserId(Long matchId, Long userId);

    void deleteByMatchIdAndUserId(Long matchId, Long userId);
}