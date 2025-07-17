package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.TeamMemberDto;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;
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

/** TeamMemberController */
@RestController
@Tag(name = "Team members", description = "Endpoints for managing team members")
@RequestMapping("/institutions/{institutionId:\\d+}/teams/{teamId:\\d+}/members")
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    public TeamMemberController(TeamMemberService teamMemberService) {
        this.teamMemberService = teamMemberService;
    }

    // =========================================================================
    // == [Root mapping: /institutions/{institutionId}/teams/{teamId}/members] =
    // =========================================================================

    /** GET */
    @Operation(
            summary = "Get team members",
            description = "Retrieves a paginated list of members for the specified team.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Team members retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid Query Parameters"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team does not exist or institution does not exist or user is"
                                + " not institution member")
    })
    @GetMapping
    public ResponseEntity<Slice<TeamMemberDto>> getTeamMembers(
            @CurrentUserId Long currentUserId,
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @ParameterObject Pageable pageable) {

        Slice<TeamMember> members =
                teamMemberService.getTeamMembers(institutionId, teamId, pageable, currentUserId);
        Slice<TeamMemberDto> memberDtos = members.map(TeamMemberDto::fromModel);

        return ResponseEntity.ok(memberDtos);
    }

    /* POST */
    @Operation(
            summary = "Add a member to a team",
            description =
                    "Adds a user as a member of the specified team. Only institution admins can add"
                            + " members.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Member added successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid Request Body"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team does not exist or institution does not exist or user is"
                            + " not institution member or user in body does not exist or user in"
                            + " body is not institution member"),
        @ApiResponse(
                responseCode = "409",
                description =
                        "Conflict - User in body is already a member of the team or is an"
                                + " institution admin")
    })
    @PostMapping
    public ResponseEntity<TeamMemberDto> addTeamMember(
            @CurrentUserId Long currentUserId,
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @Valid @RequestBody CreateTeamMemberRequest request) {

        TeamMember teamMember =
                teamMemberService.addTeamMember(institutionId, teamId, request, currentUserId);
        TeamMemberDto teamMemberDto = TeamMemberDto.fromModel(teamMember);
        return ResponseEntity.created(teamMemberDto.getUrl()).body(teamMemberDto);
    }

    // =====================================================================================
    // [Specific mapping:
    // /institutions/{institutionId}/teams/{teamId}/members/{memberId}] =
    // =====================================================================================

    /** GET */
    @Operation(
            summary = "Get a specific team member",
            description = "Retrieves a specific member of the specified team.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Team member retrieved successfully"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team member does not exist or team does not exist or"
                            + " institution does not exist or user is not institution member")
    })
    @GetMapping("/{memberId:\\d+}")
    public ResponseEntity<TeamMemberDto> getTeamMember(
            @CurrentUserId Long currentUserId,
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long memberId) {
        return teamMemberService
                .getTeamMember(institutionId, teamId, memberId, currentUserId)
                .map(TeamMemberDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** PUT */
    @Operation(
            summary = "Update a team member",
            description = "Updates the data of a specific member of the specified team.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Team member updated successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid Request Body"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team member does not exist or team does not exist or"
                            + " institution does not exist or user is not institution member")
    })
    @PutMapping("/{memberId:\\d+}")
    public ResponseEntity<TeamMemberDto> updateTeamMember(
            @CurrentUserId Long currentUserId,
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long memberId,
            @Valid @RequestBody UpdateTeamMemberRequest request) {

        TeamMember updatedMember =
                teamMemberService.updateTeamMember(
                        institutionId, teamId, memberId, request, currentUserId);
        TeamMemberDto updatedMemberDto = TeamMemberDto.fromModel(updatedMember);
        return ResponseEntity.ok(updatedMemberDto);
    }

    /* DELETE */
    @Operation(
            summary = "Delete a team member",
            description = "Deletes a specific member from the specified team.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Team member deleted successfully"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(
                responseCode = "404",
                description =
                        "Not Found - Team member does not exist or team does not exist or"
                            + " institution does not exist or user is not institution member")
    })
    @DeleteMapping("/{memberId:\\d+}")
    public ResponseEntity<Void> deleteTeamMember(
            @CurrentUserId Long currentUserId,
            @PathVariable Long institutionId,
            @PathVariable Long teamId,
            @PathVariable Long memberId) {

        teamMemberService.deleteTeamMember(institutionId, teamId, memberId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
