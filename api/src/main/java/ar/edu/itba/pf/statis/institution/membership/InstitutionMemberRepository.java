package ar.edu.itba.pf.statis.institution.membership;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstitutionMemberRepository extends JpaRepository<InstitutionMember, InstitutionMemberId> {
    boolean existsByUserId(Long userId);
    boolean existsByUserIdAndInstitutionId(Long userId, Long institutionId);
    boolean existsByInstitutionIdAndUserIdAndRole(Long institutionId, Long userId, InstitutionRole role);
    boolean existsByInstitutionIdAndUserIdAndRoleIn(Long institutionId, Long userId, Collection<InstitutionRole> roles);

    Slice<InstitutionMember> findAllByInstitutionId(Long institutionId, Pageable pageable);
    Optional<InstitutionMember> findByInstitutionIdAndUserId(Long institutionId, Long userId);
}
