package ar.edu.itba.pf.statis.team;

import org.springframework.data.jpa.domain.Specification;

public class TeamSpecifications {

    public static Specification<Team> hasInstitutionId(long institutionId) {
        return (root, _, cb) -> cb.equal(root.get("institution").get("id"), institutionId);
    }

    public static Specification<Team> hasMemberUserId(long userId) {
        return (root, _, cb) -> cb.equal(root.join("members").join("user").get("id"), userId);
    }
}
