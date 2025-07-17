package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.institution.membership.dto.InstitutionMemberDto;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;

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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** InstitutionMemberController */
@RestController
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Institution Members", description = "Endpoints for managing institution members")
@RequestMapping("/institutions/{institutionId:\\d+}/members")
public class InstitutionMemberController {

    private final InstitutionMemberService institutionMemberService;

    public InstitutionMemberController(InstitutionMemberService institutionMemberService) {
        this.institutionMemberService = institutionMemberService;
    }

    // =========================================================================
    // == [Root mapping: /institutions/{institutionId}/members] ============
    // =========================================================================

    /** GET */
    @Operation(summary = "Get institution members", description = "Retrieves a paginated list of members for the specified institution, only"
            + " members of the institution can access this endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Members retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid query parameters"),
            @ApiResponse(responseCode = "404", description = "Not Found - Institution does not exist,"
                    + " or user is not a member of the institution"),
    })
    @GetMapping
    public ResponseEntity<Slice<InstitutionMemberDto>> getMembers(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @ParameterObject Pageable pageable) {

        Slice<InstitutionMember> members = institutionMemberService.getMembers(institutionId, pageable, currentUserId);
        Slice<InstitutionMemberDto> memberDtos = members.map(InstitutionMemberDto::fromModel);

        return ResponseEntity.ok(memberDtos);
    }

    // =========================================================================
    // == [Mapping: /institutions/{institutionId}/members/{userId}] ============
    // =========================================================================

    /** GET */
    @Operation(summary = "Get institution member", description = "Retrieves a specific member of the institution, only members of the"
            + " institution can access this endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Member retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Not Found - Member or institution does not exist or"
                    + " user is not a member of the institution"),
    })
    @GetMapping("/{userId:\\d+}")
    public ResponseEntity<InstitutionMemberDto> getMember(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long userId) {

        return institutionMemberService
                .getMember(institutionId, userId, currentUserId)
                .map(InstitutionMemberDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** PATCH */
    @Operation(summary = "Update institution member", description = "Updates the role of a specific member in the institution, only admins can"
            + " update members,however only the creator of the institution can update"
            + " the role of an admin.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Member updated successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body or parameters"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User is not allowed to update this member"),
            @ApiResponse(responseCode = "404", description = "Not Found - Member or institution does not exist or"
                    + " user is not a member of the institution"),
            @ApiResponse(responseCode = "409", description = "Conflict - Member is in a team and cannot be updated to admin"),
    })
    @PatchMapping("/{userId:\\d+}")
    public ResponseEntity<InstitutionMemberDto> updateMember(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long userId,
            @Valid @RequestBody UpdateInstitutionMemberRequest request) {

        InstitutionMember updatedMember = institutionMemberService.updateMember(
                institutionId, userId, request, currentUserId);
        return ResponseEntity.ok(InstitutionMemberDto.fromModel(updatedMember));
    }

    /** DELETE */
    @Operation(summary = "Delete institution member", description = "Deletes a specific member from the institution, only admins can delete"
            + " members, however only the creator of the institution can delete an"
            + " admin.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Member deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User is not allowed to delete this member"),
            @ApiResponse(responseCode = "404", description = "Not Found - Member or institution does not exist or"
                    + " user is not a member of the institution"),
            @ApiResponse(responseCode = "409", description = "Conflict - Member is in a team and cannot be deleted"),
    })
    @DeleteMapping("/{userId:\\d+}")
    public ResponseEntity<Void> deleteMember(
            @CurrentUserId Long currentUserId,
            @PathVariable long institutionId,
            @PathVariable long userId) {

        institutionMemberService.deleteMember(institutionId, userId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
