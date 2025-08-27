package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.InstitutionDto;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Institutions", description = "Endpoints for managing institutions")
@RequestMapping("/institutions")
public class InstitutionController {

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    // =========================================================================
    // == [Root mapping: /institutions] =========================================
    // ========================================================================

    /** POST */
    @Operation(summary = "Create institution", description = "Creates a new institution with the provided details. The authenticated user"
            + " will be set as the creator of the institution, only one institution can"
            + " be created per user. **Side effect:** Creating an institution will automatically"
            + " decline all other pending invitations for the user.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Institution created successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body or user already has an institution"),
            @ApiResponse(responseCode = "409", description = "Conflict - User already is in an institution")
    })
    @PostMapping
    public ResponseEntity<InstitutionDto> createInstitution(
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateInstitutionRequest request) {

        Institution institution = institutionService.createInstitution(request, currentUserId);
        InstitutionDto institutionDto = InstitutionDto.fromModel(institution);

        return ResponseEntity.created(institutionDto.getUrl()).body(institutionDto);
    }

    // =========================================================================
    // == [Mapping: /institutions/{id}] =========================================
    // ========================================================================

    /** GET */
    @Operation(summary = "Get institution", description = "Retrieves the details of an institution. The requester must be a member of the"
            + " institution.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Institution retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Institution not found or user is not a member of the institution")
    })
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<InstitutionDto> getInstitution(
            @CurrentUserId Long currentUserId, @PathVariable long id) {
        return institutionService
                .getInstitutionById(id, currentUserId)
                .map(InstitutionDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** PUT */
    @Operation(summary = "Update institution", description = "Updates the details of an institution. Only institution admins can update the"
            + " institution.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Institution updated successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User is not an admin of the institution"),
            @ApiResponse(responseCode = "404", description = "Institution not found or user is not a member of the institution")
    })
    @PutMapping("/{id:\\d+}")
    public ResponseEntity<InstitutionDto> updateInstitution(
            @CurrentUserId Long currentUserId,
            @PathVariable long id,
            @Valid @RequestBody UpdateInstitutionRequest request) {

        Institution institution = institutionService.updateInstitution(id, request, currentUserId);
        InstitutionDto institutionDto = InstitutionDto.fromModel(institution);

        return ResponseEntity.ok(institutionDto);
    }
}
