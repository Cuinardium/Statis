package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.dto.TeamDto;
import ar.edu.itba.pf.statis.team.dto.TeamQuery;
import ar.edu.itba.pf.statis.team.dto.UpdateTeamRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

/** TeamController */
@RestController
@Tag(name = "Teams", description = "Endpoints for managing teams")
@RequestMapping("/institutions/{institutionId:\\d+}/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    // ====================================================================
    // == [Root mapping: /institutions/{institutionId}/teams] =========
    // ====================================================================

    /** GET */
    @Operation(
            summary = "Get teams by institution",
            description = "Retrieves a paginated list of teams for the specified institution.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Teams retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid Query Parameters"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Institution does not exist or user is not member")
    })
    @GetMapping
    public ResponseEntity<Slice<TeamDto>> getTeamsByInstitution(
            @PathVariable Long institutionId,
            @CurrentUserId Long currentUserId,
            @Valid @ParameterObject TeamQuery query,
            @ParameterObject Pageable pageable) {

        Slice<Team> teams =
                teamService.findTeamsByInstitution(institutionId, currentUserId, query, pageable);
        Slice<TeamDto> teamDtos = teams.map(TeamDto::fromEntity);
        return ResponseEntity.ok(teamDtos);
    }

    /** POST */
    @Operation(
            summary = "Create a new team",
            description = "Creates a new team in the institution, only admins can create teams.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Team created successfully. Returns the created team."),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description = "Not Found - Institution does not exist or user is not member"),
        @ApiResponse(
                responseCode = "409",
                description = "Conflict - Team with the same name already exists")
    })
    @PostMapping
    public ResponseEntity<TeamDto> createTeam(
            @PathVariable Long institutionId,
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateTeamRequest request) {

        Team team = teamService.createTeam(request, institutionId, currentUserId);
        TeamDto teamDto = TeamDto.fromEntity(team);

        return ResponseEntity.created(teamDto.getUrl()).body(teamDto);
    }

    // ====================================================================
    // == [Mapping: /institutions/{institutionId}/teams/{id}] =====
    // ====================================================================

    /** GET */
    @Operation(
            summary = "Get team by ID",
            description =
                    "Retrieves a team by its ID. Only members of the institution can access this"
                            + " endpoint.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Team retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team does not exist or user is not member of the institution")
    })
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<TeamDto> getTeam(
            @PathVariable Long institutionId,
            @PathVariable Long id,
            @CurrentUserId Long currentUserId) {

        return teamService
                .getTeamById(id, institutionId, currentUserId)
                .map(TeamDto::fromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** PUT */
    @Operation(
            summary = "Update team by ID",
            description =
                    "Updates a team by its ID. Only admins of the institution can access this"
                            + " endpoint.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Team updated successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team does not exist or user is not member of the institution"),
        @ApiResponse(
                responseCode = "409",
                description = "Conflict - Team with the same name already exists")
    })
    @PutMapping("/{id:\\d+}")
    public ResponseEntity<TeamDto> updateTeam(
            @PathVariable Long institutionId,
            @PathVariable Long id,
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody UpdateTeamRequest request) {

        Team team = teamService.updateTeam(id, institutionId, currentUserId, request);
        TeamDto teamDto = TeamDto.fromEntity(team);

        return ResponseEntity.ok(teamDto);
    }

    /** DELETE */
    @Operation(
            summary = "Delete team by ID",
            description =
                    "Deletes a team by its ID. Only admins of the institution can access this"
                            + " endpoint.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Team deleted successfully"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team does not exist or user is not member of the institution")
    })
    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> deleteTeam(
            @PathVariable Long institutionId,
            @PathVariable Long id,
            @CurrentUserId Long currentUserId) {

        teamService.deleteTeam(id, institutionId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
