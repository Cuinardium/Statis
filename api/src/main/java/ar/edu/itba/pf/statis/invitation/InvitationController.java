package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationDto;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;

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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** InvitationController */
@RestController
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Invitations", description = "Endpoints for managing invitations to institutions")
@RequestMapping("/invitations")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    // =========================================================================
    // == [Root mapping: /invitations] =========================================
    // =========================================================================

    /** GET */
    @Operation(
            summary = "Get invitations",
            description = "Retrieves a paginated list of invitations for the authenticated user.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Invitations retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid query parameters"),
        @ApiResponse(
                responseCode = "403",
                description =
                        "Tried to filter invitations by institution, but user is not an admin of"
                            + " the institution or tried to filter by user but not the user itself"),
        @ApiResponse(responseCode = "404", description = "Not Found - Tried to filter by institution and user is not member of the institution" 
                            + " or institution does not exist"),
    })
    @GetMapping
    public ResponseEntity<Slice<InvitationDto>> getInvitations(
            @CurrentUserId Long currentUserId,
            @Valid @ParameterObject InvitationQuery query,
            @ParameterObject Pageable pageable) {

        Slice<Invitation> invitations =
                invitationService.findInvitations(query, pageable, currentUserId);
        Slice<InvitationDto> invitationDtos = invitations.map(InvitationDto::fromModel);

        return ResponseEntity.ok(invitationDtos);
    }

    /** POST */
    @Operation(
            summary = "Create invitation",
            description =
                    "Creates a new invitation. Only institution admins can create invitations.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Invitation created successfully"),
        @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(responseCode = "404", description = "User with given email not found"),
        @ApiResponse(
                responseCode = "409",
                description = "Conflict - User already in an institution or invitation already sent")
    })
    @PostMapping
    public ResponseEntity<InvitationDto> createInvitation(
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateInvitationRequest request) {

        Invitation invitation = invitationService.createInvitation(request, currentUserId);
        InvitationDto invitationDto = InvitationDto.fromModel(invitation);

        return ResponseEntity.created(invitationDto.getUrl()).body(invitationDto);
    }

    // =========================================================================
    // == [ID mapping: /invitations/{id}] ======================================
    // =========================================================================

    /** GET */
    @Operation(
            summary = "Get invitation by ID",
            description =
                    "Retrieves an invitation by its ID. Only the invited user or admin can access"
                            + " it.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Invitation found and returned"),
        @ApiResponse(responseCode = "404", description = "Invitation not found or not accessible")
    })
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> getInvitation(
            @CurrentUserId Long currentUserId, @PathVariable long id) {

        return invitationService
                .getInvitationById(id, currentUserId)
                .map(InvitationDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** PATCH */
    @Operation(
            summary = "Accept or decline invitation",
            description =
                    "Accepts or declines an invitation. Only the invited user can accept or"
                            + " decline. **Side effect:** Accepting an invitation will automatically"
                            + " decline all other pending invitations for the user.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Invitation accepted or declined successfully"),
        @ApiResponse(
                responseCode = "400",
                description =
                        "Bad Request - Invalid request body or invitation already"
                                + " accepted/declined"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not the invited user"),
        @ApiResponse(responseCode = "404", description = "Invitation not found or not accessible")
    })
    @PatchMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> updateInvitation(
            @CurrentUserId Long currentUserId,
            @PathVariable long id,
            @Valid @RequestBody UpdateInvitationRequest request) {

        Invitation invitation = invitationService.updateInvitation(id, request, currentUserId);
        InvitationDto invitationDto = InvitationDto.fromModel(invitation);

        return ResponseEntity.ok(invitationDto);
    }

    /** DELETE */
    @Operation(
            summary = "Delete invitation",
            description = "Deletes an invitation. Only institution admins can delete.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Invitation deleted successfully"),
        @ApiResponse(
                responseCode = "403",
                description = "Forbidden - User is not an admin of the institution"),
        @ApiResponse(responseCode = "404", description = "Invitation not found")
    })
    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> deleteInvitation(
            @CurrentUserId Long currentUserId, @PathVariable long id) {

        invitationService.deleteInvitation(id, currentUserId);

        return ResponseEntity.noContent().build();
    }
}
