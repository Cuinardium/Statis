package ar.edu.itba.pf.statis.team.membership;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** TeamMemberRepository */
public interface TeamMemberRepository
        extends JpaRepository<TeamMember, TeamMemberId>, JpaSpecificationExecutor<TeamMember> {

    Slice<TeamMember> findAllByTeamId(long teamId, Pageable pageable);

    boolean existsByTeamIdAndUserId(Long id, long userId);

    Optional<TeamMember> findByTeamIdAndUserId(long teamId, long memberId);

    boolean existsByUserId(long userId);

    /**
     * Checks if a user is a member of any team that participates in a specific training.
     * This query joins through Team -> TrainingTemplate -> Training to find
     * if the user belongs to any team associated with the training.
     *
     * @param userId The ID of the user
     * @param trainingId The ID of the training
     * @return true if the user is a member of any team in the training, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(tm) > 0 THEN true ELSE false END " +
           "FROM TeamMember tm " +
           "JOIN tm.team t " +
           "JOIN t.trainingTemplates tt " +
           "JOIN tt.trainings tr " +
           "WHERE tm.user.id = :userId " +
           "AND tr.id = :trainingId")
    boolean existsByUserIdAndTrainingId(@Param("userId") Long userId, @Param("trainingId") Long trainingId);
}
