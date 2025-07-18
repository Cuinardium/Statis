package ar.edu.itba.pf.statis.match;

import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class MatchSpecifications {

    private MatchSpecifications() {}

    public static Specification<Match> hasTeamId(long teamId) {
        return (root, _, cb) -> cb.equal(root.get("team").get("id"), teamId);
    }

    public static Specification<Match> hasDate(LocalDate matchDate) {
        return (root, _, cb) -> cb.equal(cb.function("DATE", LocalDate.class, root.get("datetime")), matchDate);
    }

    public static Specification<Match> hasOpponent(String opponent) {
        return (root, _, cb) -> cb.equal(root.get("opponent"), opponent);
    }

    public static Specification<Match> afterDateTime(LocalDateTime dateTime) {
        return (root, _, cb) -> cb.greaterThan(root.get("datetime"), dateTime);
    }
}
