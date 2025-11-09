package ar.edu.itba.pf.statis.invitation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** InvitationRepository */
public interface InvitationRepository
        extends JpaRepository<Invitation, Long>, JpaSpecificationExecutor<Invitation> {

    boolean existsByInvitedUserIdAndInstitutionId(long inviteeId, long institutionId);

    List<Invitation> findAllByInvitedUserIdAndStatus(Long id, InvitationStatus status);

    java.util.Optional<Invitation> findByInvitedUserIdAndInstitutionIdAndStatus(long userId, long institutionId, InvitationStatus status);
}
