package ar.edu.itba.pf.statis.match.event;

import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;
import ar.edu.itba.pf.statis.match.event.dto.EventQuery;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Service interface for managing match events. */
public interface EventService {
    /**
     * Creates a new event for the given match.
     *
     * @param institutionId      The ID of the institution.
     * @param teamId             The ID of the team.
     * @param matchId            The ID of the match.
     * @param createEventRequest The event creation request DTO.
     * @param requesterId        The ID of the user creating the event.
     * @return The created Event entity.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException if the
     *     requester is not an admin of the institution.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     * @throws ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException if the user participant is
     *     not assigned to the match.
     */
    Event createEvent(
            long institutionId,
            long teamId,
            long matchId,
            CreateEventRequest createEventRequest,
            long requesterId);



    /**
     * Deletes an event by its ID and match ID.
     *
     * @param institutionId The ID of the institution.
     * @param teamId        The ID of the team.
     * @param matchId       The ID of the match.
     * @param eventId       The ID of the event.
     * @param requesterId   The ID of the user requesting the event.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     * @throws ar.edu.itba.pf.statis.match.event.exception.MatchNotFoundException if the event does not
     *     exist.
     */
    void deleteEvent(long institutionId, long teamId, long matchId, long eventId, long requesterId);




    /**
     * Updates an event by its ID and match ID.
     *
     * @param institutionId The ID of the institution.
     * @param teamId        The ID of the team.
     * @param matchId       The ID of the match.
     * @param eventId       The ID of the event.
     * @param createEventRequest The event update request DTO.
     * @param requesterId   The ID of the user requesting the event.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     * @throws ar.edu.itba.pf.statis.match.event.exception.MatchNotFoundException if the event does not
     *     exist.
     * @throws ar.edu.itba.pf.statis.match.assignment.exception.PlayerNotAssignedException if the user participant is
     *     not assigned to the match.
     */
    Event updateEvent(long institutionId, long teamId, long matchId, long eventId,
            CreateEventRequest createEventRequest, long requesterId);

    /**
     * Retrieves an event by its ID and match ID.
     *
     * @param institutionId The ID of the institution.
     * @param teamId        The ID of the team.
     * @param matchId       The ID of the match.
     * @param eventId       The ID of the event.
     * @param requesterId   The ID of the user requesting the event.
     * @return The Event entity or empty optional if not present.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     */
    Optional<Event> getEventById(
            long institutionId, long teamId, long matchId, long eventId, long requesterId);

    /**
     * Retrieves all events for a match, optionally filtered by query.
     *
     * @param institutionId The ID of the institution.
     * @param teamId        The ID of the team.
     * @param matchId       The ID of the match.
     * @param query         The event query DTO.
     * @param pageable      The pagination information.
     * @param requesterId   The ID of the user requesting the events.
     * @return A page of Event entities.
     * @throws ar.edu.itba.pf.statis.team.exception.TeamNotFoundException if the team does not exist
     *     or is not accessible.
     * @throws ar.edu.itba.pf.statis.match.exception.MatchNotFoundException if the match does not
     *     exist.
     */
    Page<Event> findEvents(
            long institutionId,
            long teamId,
            long matchId,
            EventQuery query,
            Pageable pageable,
            long requesterId);
}
