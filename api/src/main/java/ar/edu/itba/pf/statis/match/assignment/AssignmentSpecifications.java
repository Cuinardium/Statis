package ar.edu.itba.pf.statis.match.assignment;

import org.springframework.data.jpa.domain.Specification;

public class AssignmentSpecifications {

    private AssignmentSpecifications() {}

    public static Specification<Assignment> hasMatchId(long matchId) {
        return (root, _, cb) -> cb.equal(root.get("match").get("id"), matchId);
    }

    public static Specification<Assignment> hasUserId(long userId) {
        return (root, _, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Assignment> hasTeamId(long teamId) {
        return (root, _, cb) -> cb.equal(root.get("match").get("team").get("id"), teamId);
    }
}