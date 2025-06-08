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

    @Query("""
                SELECT CASE WHEN COUNT(im) > 0 THEN true ELSE false END
                FROM InstitutionMember im1
                JOIN InstitutionMember im2 ON im1.institution.id = im2.institution.id
                WHERE im1.user.id = :userId AND im2.user.id = :otherUserId
            """)
    boolean existsSharedInstitution(
            @Param("userId") Long userId, @Param("otherUserId") Long otherUserId);
}
