package ar.edu.itba.pf.statis.team;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** TeamRepository */
public interface TeamRepository extends JpaRepository<Team, Long>, JpaSpecificationExecutor<Team> {

    // find by name and institutionid
    boolean existsByNameAndInstitutionId(String name, Long institutionId);
}
