package ar.edu.itba.pf.statis.training;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.training.dto.CreateTrainingTemplateRequest;
import ar.edu.itba.pf.statis.training.dto.TrainingTemplateDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Training Templates", description = "Training template management")
@RequestMapping("/institutions/{institutionId:\\d+}/training-templates")
public class TrainingTemplateController {

    private final TrainingService trainingService;

    public TrainingTemplateController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @PostMapping
    @Operation(summary = "Create a training template", description = "Creates a new training template within an institution")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Training template created successfully"),
            @ApiResponse(responseCode = "403", description = "User is not an admin of institution"),
            @ApiResponse(responseCode = "404", description = "Institution or team not found"),
            @ApiResponse(responseCode = "409", description = "Training template conflicts with existing template")
    })
    public ResponseEntity<TrainingTemplateDto> createTrainingTemplate(
            @PathVariable long institutionId,
            @Valid @RequestBody CreateTrainingTemplateRequest createTrainingTemplateRequest,
            @CurrentUserId Long requesterId) {

        TrainingTemplate template = trainingService.createTrainingTemplate(
                institutionId, createTrainingTemplateRequest, requesterId);
        return ResponseEntity.ok(TrainingTemplateDto.fromModel(template));
    }

    @DeleteMapping("/{templateId:\\d+}")
    @Operation(summary = "Delete a training template", description = "Deletes an existing training template")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Training template deleted successfully"),
            @ApiResponse(responseCode = "403", description = "User is not an admin of institution"),
            @ApiResponse(responseCode = "404", description = "Institution or training template not found")
    })
    public ResponseEntity<Void> deleteTrainingTemplate(
            @PathVariable long institutionId,
            @PathVariable long templateId,
            @CurrentUserId Long requesterId) {
        trainingService.deleteTrainingTemplate(institutionId, templateId, requesterId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get all training templates", description = "Retrieves all training templates from an institution")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Training templates retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Institution not found"),
            @ApiResponse(responseCode = "403", description = "User is not an admin of institution")
    })
    public ResponseEntity<List<TrainingTemplateDto>> getTrainingTemplates(
            @PathVariable long institutionId, @CurrentUserId Long requesterId) {

        List<TrainingTemplate> templates = trainingService.getTrainingTemplates(institutionId, requesterId);
        List<TrainingTemplateDto> templateDtos = templates.stream().map(TrainingTemplateDto::fromModel).toList();
        return ResponseEntity.ok(templateDtos);
    }
}