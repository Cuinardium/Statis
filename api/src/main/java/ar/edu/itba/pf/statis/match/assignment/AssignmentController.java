package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.match.assignment.Assignment;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignPlayerRequest;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentDto;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentResponseDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Match Assignments", description = "Endpoints for managing player assignments to matches")
@RequestMapping("/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/matches/{matchId:\\d+}/players")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    /** POST */
    @Operation(
            summary = "Assign player to match",
            description = "Assigns a player to a match. Only institution admins can assign players. Cannot assign to matches in the past.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Player assigned successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Match is in the past, player not team member, or player already assigned"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Institution/Team/Match/Player does not exist or user is not institution member")
    })
    @PostMapping
    public ResponseEntity<AssignmentResponseDto> assignPlayerToMatch(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody AssignPlayerRequest request) {
        Assignment assignment = assignmentService.assignPlayerToMatch(institutionId, teamId, matchId, request.getPlayerId(), currentUserId);
        AssignmentResponseDto dto = AssignmentResponseDto.fromEntity(assignment, "Player assigned successfully");
        return ResponseEntity.status(201).body(dto);
    }

    /** GET */
    @Operation(
            summary = "Get players assigned to match",
            description = "Retrieves all players assigned to a match. Team members and institution admins can access this endpoint.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Players retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Institution/Team/Match does not exist or user is not institution member")
    })
    @GetMapping
    public ResponseEntity<List<AssignmentDto>> getMatchPlayers(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @CurrentUserId Long currentUserId) {
        List<Assignment> assignments = assignmentService.getMatchPlayers(institutionId, teamId, matchId, currentUserId);
        List<AssignmentDto> dtos = assignments.stream()
                .map(AssignmentDto::fromEntity)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    /** DELETE */
    @Operation(
            summary = "Remove player from match",
            description = "Removes a player from a match. Only institution admins can remove players. Cannot remove from matches in the past.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Player removed successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Match is in the past or player not assigned"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Institution/Team/Match does not exist or user is not institution member")
    })
    @DeleteMapping("/{playerId:\\d+}")
    public ResponseEntity<Void> removePlayerFromMatch(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @PathVariable Long playerId,
            @CurrentUserId Long currentUserId) {
        assignmentService.removePlayerFromMatch(institutionId, teamId, matchId, playerId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}