package ar.edu.itba.pf.statis.invitation;

import org.springframework.data.jpa.domain.Specification;

public class InvitationSpecifications {

    private InvitationSpecifications() {
    }

    public static Specification<Invitation> hasUserId(long userId) {
        return (root, _, cb) -> cb.equal(root.get("invitedUser").get("id"), userId);
    }

    public static Specification<Invitation> hasInstitutionId(long institutionId) {
        return (root, _, cb) -> cb.equal(root.get("institution").get("id"), institutionId);
    }
}
