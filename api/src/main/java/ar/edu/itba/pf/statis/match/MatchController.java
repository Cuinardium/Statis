package ar.edu.itba.pf.statis.match;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.MatchDto;
import ar.edu.itba.pf.statis.match.dto.UpdateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.MatchQuery;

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
@Tag(name = "Matches", description = "Endpoints for managing team matches")
@RequestMapping("/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/matches")
public class MatchController {

    // =========================================================================
    // == [Root mapping: /institutions/{institutionId}/teams/{teamId}/matches] ==
    // =========================================================================

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    /** GET */
    @Operation(
            summary = "Get matches by team",
            description = "Retrieves a paginated list of matches for the specified team. Results are sorted by date in descending order.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Matches retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid Query Parameters"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not a team member or institution admin"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Team does not exist in the institution")
    })
    @GetMapping
    public ResponseEntity<Slice<MatchDto>> getMatchesByTeam(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @CurrentUserId Long currentUserId,
            @ParameterObject MatchQuery query,
            @ParameterObject Pageable pageable) {
        Slice<Match> matches = matchService.findMatches(institutionId, teamId, query, pageable, currentUserId);
        Slice<MatchDto> matchDtos = matches.map(MatchDto::fromEntity);
        return ResponseEntity.ok(matchDtos);
    }

    /** POST */
    @Operation(
            summary = "Create a new match",
            description = "Creates a new match for the team. Only institution admins can create matches.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Match created successfully. Returns the created match."),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body or future date validation"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Team does not exist in the institution")
    })
    @PostMapping
    public ResponseEntity<MatchDto> createMatch(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateMatchRequest request) {
        Match match = matchService.createMatch(institutionId, teamId, request, currentUserId);
        MatchDto matchDto = MatchDto.fromEntity(match);
        return ResponseEntity.created(matchDto.getUrl()).body(matchDto);
    }

    // =========================================================================
    // == [Mapping: /institutions/{institutionId}/teams/{teamId}/matches/{id}] ==
    // =========================================================================

    /** GET */
    @Operation(
            summary = "Get match by ID",
            description = "Retrieves a match by its ID. Team members and institution admins can access this endpoint.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Match retrieved successfully"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not a team member or institution admin"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Match does not exist or team does not exist in the institution")
    })
    @GetMapping("/{matchId:\\d+}")
    public ResponseEntity<MatchDto> getMatch(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @CurrentUserId Long currentUserId) {
        Match match = matchService.getMatchById(institutionId, teamId, matchId, currentUserId);
        MatchDto matchDto = MatchDto.fromEntity(match);
        return ResponseEntity.ok(matchDto);
    }

    /** PUT */
    @Operation(
            summary = "Update match by ID",
            description = "Updates a match by its ID. Only institution admins can update matches. Cannot update matches in the past.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Match updated successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body or match is in the past"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Match does not exist or team does not exist in the institution")
    })
    @PutMapping("/{matchId:\\d+}")
    public ResponseEntity<MatchDto> updateMatch(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody UpdateMatchRequest request) {
        Match match = matchService.updateMatch(institutionId, teamId, matchId, request, currentUserId);
        MatchDto matchDto = MatchDto.fromEntity(match);
        return ResponseEntity.ok(matchDto);
    }

    /** DELETE */
    @Operation(
            summary = "Delete match by ID",
            description = "Deletes a match by its ID. Only institution admins can delete matches. Cannot delete matches in the past.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Match deleted successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Match is in the past"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Match does not exist or team does not exist in the institution")
    })
    @DeleteMapping("/{matchId:\\d+}")
    public ResponseEntity<Void> deleteMatch(
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long matchId,
            @CurrentUserId Long currentUserId) {
        matchService.deleteMatch(institutionId, teamId, matchId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
