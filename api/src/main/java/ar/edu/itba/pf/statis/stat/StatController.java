package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.stat.dto.MatchAssignmentStatsDto;
import ar.edu.itba.pf.statis.stat.dto.MatchStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamMemberStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Statistics", description = "Endpoints for retrieving statistics from matches")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    // ===============================================
    // ================= [ TEAM STATS ] ================
    // ===============================================

    @Operation(
            summary = "Get team statistics",
            description =
                    "Retrieves statistics derived from team's matches, all institution members can"
                            + " access this endpoint")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team does not exist or institution does not exist or user is"
                                + " not institution member")
    })
    @GetMapping("/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/stats")
    public ResponseEntity<TeamStatsDto> getTeamStats(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long teamId) {
        return ResponseEntity.ok(statService.getTeamStats(institutionId, teamId, currentUserId));
    }

    // ===============================================
    // ============== [ TEAM MEMBER STATS ] ===========
    // ===============================================

    @Operation(
            summary = "Get team member statistics",
            description =
                    "Retrieves statistics derived from a team member's matches, all institution"
                            + " members can access this endpoint")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team does not exist or institution does not exist or user is"
                                + " not institution member")
    })
    @GetMapping(
            "/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/members/{memberId:\\d+}/stats")
    public ResponseEntity<TeamMemberStatsDto> getTeamMemberStats(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long teamId,
            @PathVariable long memberId) {
        return ResponseEntity.ok(
                statService.getTeamMemberStats(institutionId, teamId, memberId, currentUserId));
    }

    // ===============================================
    // ================= [ MATCH STATS ] ===============
    // ===============================================

    @Operation(
            summary = "Get match statistics",
            description =
                    "Retrieves statistics derived from a match, all institution members can access"
                            + " this endpoint")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Match does not exist or user is not institution member")
    })
    @GetMapping(
            "/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/matches/{matchId:\\d+}/stats")
    public ResponseEntity<MatchStatsDto> getMatchStats(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long teamId,
            @PathVariable long matchId) {
        return ResponseEntity.ok(
                statService.getMatchStats(institutionId, teamId, matchId, currentUserId));
    }

    // ===============================================
    // ============ [ MATCH ASSIGNMENT STATS ] =========
    // ===============================================

    @Operation(
            summary = "Get match assignment statistics",
            description =
                    "Retrieves statistics derived from a player's assignment in a match, all"
                            + " institution members can access this endpoint")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Match does not exist or user is not institution member")
    })
    @GetMapping(
            "/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/matches/{matchId:\\d+}/assignments/{playerId:\\d+}/stats")
    public ResponseEntity<MatchAssignmentStatsDto> getMatchAssignmentStats(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long teamId,
            @PathVariable long matchId,
            @PathVariable long playerId) {
        return ResponseEntity.ok(
                statService.getMatchAssignmentStats(
                        institutionId, teamId, matchId, playerId, currentUserId));
    }
}
