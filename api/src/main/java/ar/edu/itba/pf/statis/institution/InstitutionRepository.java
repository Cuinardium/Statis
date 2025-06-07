package ar.edu.itba.pf.statis.institution;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;

/** InstitutionRepository */
public interface InstitutionRepository extends JpaRepository<Institution, Long> {

    // Add extra methods
    boolean existsByMembersUserId(Long userId);

    boolean existsByUserIdAndInstitutionId(Long userId, Long institutionId);

    boolean existsByIdAndMembersUserIdAndMembersRole(Long institutionId,
                                                     Long userId,
                                                     InstitutionRole role);
}
