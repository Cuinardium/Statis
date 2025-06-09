package ar.edu.itba.pf.statis.institution.membership;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface InstitutionMemberRepository
        extends JpaRepository<InstitutionMember, InstitutionMemberId> {
    boolean existsByUserId(Long userId);

    boolean existsByUserIdAndInstitutionId(Long userId, Long institutionId);

    boolean existsByInstitutionIdAndUserIdAndRole(
            Long institutionId, Long userId, InstitutionRole role);

    boolean existsByInstitutionIdAndUserIdAndRoleIn(
            Long institutionId, Long userId, Collection<InstitutionRole> roles);

    Slice<InstitutionMember> findAllByInstitutionId(Long institutionId, Pageable pageable);

    Optional<InstitutionMember> findByInstitutionIdAndUserId(Long institutionId, Long userId);

    @Query(
            """
            select case when (count(im) > 0) then true else false end
            from InstitutionMember im
            where im.user.id = :userid
              and im.institution.id in (
                  select im2.institution.id from InstitutionMember im2 where im2.user.id = :otheruserid
              )
            """)
    boolean existsSharedInstitution(
            @Param("userId") Long userId, @Param("otherUserId") Long otherUserId);
}
