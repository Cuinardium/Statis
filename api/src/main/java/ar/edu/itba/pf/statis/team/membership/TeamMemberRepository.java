package ar.edu.itba.pf.statis.team.membership;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/** TeamMemberRepository */
public interface TeamMemberRepository
        extends JpaRepository<TeamMember, TeamMemberId>, JpaSpecificationExecutor<TeamMember> {

    Slice<TeamMember> findAllByTeamId(long teamId, Pageable pageable);

    boolean existsByTeamIdAndUserId(Long id, long userId);

    Optional<TeamMember> findByTeamIdAndUserId(long teamId, long memberId);

    boolean existsByUserId(long userId);
}
