package ar.edu.itba.pf.statis.match.event;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;
import ar.edu.itba.pf.statis.match.event.dto.EventDto;
import ar.edu.itba.pf.statis.match.event.dto.EventQuery;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Match Events", description = "Endpoints for managing events in matches")
@RequestMapping(
        "/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/matches/{matchId:\\d+}/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /** POST */
    @Operation(
            summary = "Create an event in a match",
            description = "Creates an event in a match. Only institution admins can create events.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Event created successfully"),
        @ApiResponse(
                responseCode = "400",
                description =
                        "Bad Request - Invalid request or event participant is not assigned to the"
                                + " match"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Institution/Team/Match does not exist or user is not"
                                + " institution member"),
    })
    @PostMapping
    public ResponseEntity<EventDto> createEvent(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateEventRequest request) {
        Event event =
                eventService.createEvent(institutionId, teamId, matchId, request, currentUserId);
        EventDto dto = EventDto.fromEntityWithClientId(event, request.getClientId());
        return ResponseEntity.created(dto.getUrl()).body(dto);
    }

    /** GET */
    @Operation(
            summary = "Get events of a match",
            description =
                    "Retrieves events of a match with optional filtering and pagination."
                            + " Institution members can access this endpoint.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Events retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid query parameters"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Institution/Team/Match does not exist or user is not"
                                + " institution member")
    })
    @GetMapping
    public ResponseEntity<Slice<EventDto>> getMatchEvents(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @Valid @ParameterObject EventQuery query,
            @ParameterObject Pageable pageable,
            @CurrentUserId Long currentUserId) {
        Slice<Event> events =
                eventService.findEvents(
                        institutionId, teamId, matchId, query, pageable, currentUserId);
        Slice<EventDto> dtos = events.map(EventDto::fromEntity);
        return ResponseEntity.ok(dtos);
    }

    // =================== /{id} =============================================

    /* GET */
    @Operation(
            summary = "Get event of a match by ID",
            description =
                    "Retrieves an event of a match. Institution members can access this endpoint.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Institution/Team/Match/Event does not exist or user is not"
                                + " institution member")
    })
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<EventDto> getMatchEvent(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @PathVariable Long id,
            @CurrentUserId Long currentUserId) {
        return eventService
                .getEventById(institutionId, teamId, matchId, id, currentUserId)
                .map(EventDto::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /* PUT */
    @Operation(
            summary = "Update event by ID",
            description = "Updates an event by its ID, Only admins can update events. This endpoint does not support partial updates")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event updated successfully"),
        @ApiResponse(
                responseCode = "400",
                description =
                        "Bad Request - Invalid request or event participant is not assigned to the"
                                + " match"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Institution/Team/Event does not exist or user is not"
                                + " institution member")
    })
    @PutMapping("/{id:\\d+}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @PathVariable Long id,
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateEventRequest request) {
        Event event =
                eventService.updateEvent(
                        institutionId, teamId, matchId, id, request, currentUserId);
        EventDto eventDto = EventDto.fromEntity(event);
        return ResponseEntity.ok(eventDto);
    }

    /* DELETE */
    @Operation(
            summary = "Delete event by ID",
            description = "Deletes an event by its ID, Only admins can delete events.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Event deleted successfully"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Institution/Team/Event does not exist or user is not"
                                + " institution member")
    })
    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @PathVariable Long id,
            @CurrentUserId Long currentUserId) {
        eventService.deleteEvent(institutionId, teamId, matchId, id, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
