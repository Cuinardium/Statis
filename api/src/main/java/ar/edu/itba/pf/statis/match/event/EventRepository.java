package ar.edu.itba.pf.statis.match.event;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EventRepository
        extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {
    @EntityGraph(value = "Event.withParticipants", type = EntityGraph.EntityGraphType.LOAD)
    Optional<Event> findByIdAndMatchId(long eventId, long matchId);

    @EntityGraph(value = "Event.withParticipants", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdWithParticipants(@Param("id") Long id);
}
