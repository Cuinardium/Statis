package ar.edu.itba.pf.statis.training.absence;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.training.absence.dto.CreateTrainingAbsenceRequest;
import ar.edu.itba.pf.statis.training.absence.dto.TrainingAbsenceDto;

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
@Tag(name = "Training Absences", description = "Training absence management")
@RequestMapping("/institutions/{institutionId:\\d+}/trainings/{trainingId:\\d+}/absences")
public class TrainingAbsenceController {

    private final TrainingAbsenceService trainingAbsenceService;

    public TrainingAbsenceController(TrainingAbsenceService trainingAbsenceService) {
        this.trainingAbsenceService = trainingAbsenceService;
    }

    @PostMapping
    @Operation(summary = "Create training absence", description = "Creates a new training absence for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Training absence created successfully"),
            @ApiResponse(responseCode = "404", description = "Institution not found or training not found"),
            @ApiResponse(responseCode = "403", description = "User is not supposed to attend training or is not the user making the request"),
            @ApiResponse(responseCode = "409", description = "User is already absent in this training")
    })
    public ResponseEntity<TrainingAbsenceDto> createTrainingAbsence(
            @PathVariable long institutionId,
            @PathVariable long trainingId,
            @CurrentUserId Long requesterId,
            @Valid @RequestBody CreateTrainingAbsenceRequest createTrainingAbsenceRequest) {

        TrainingAbsence trainingAbsence = trainingAbsenceService.createTrainingAbsence(
                institutionId, trainingId, createTrainingAbsenceRequest, requesterId);

        TrainingAbsenceDto trainingAbsenceDto = TrainingAbsenceDto.fromModel(trainingAbsence);
        
        return ResponseEntity.created(trainingAbsenceDto.getUrl()).body(trainingAbsenceDto);
    }

    @DeleteMapping("/{userId:\\d+}")
    @Operation(summary = "Delete training absence", description = "Deletes an existing training absence")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Training absence deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Institution not found or training not found"),
            @ApiResponse(responseCode = "403", description = "User is not the user")
    })
    public ResponseEntity<Void> deleteTrainingAbsence(
            @PathVariable long institutionId,
            @PathVariable long trainingId,
            @PathVariable long userId,
            @CurrentUserId Long requesterId) {
        trainingAbsenceService.deleteTrainingAbsence(institutionId, trainingId, userId, requesterId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get training absences", description = "Retrieves all training absences for a specific training")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Training absences retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Institution not found"),
            @ApiResponse(responseCode = "404", description = "Training not found")
    })
    public ResponseEntity<List<TrainingAbsenceDto>> getTrainingAbsences(
            @PathVariable long institutionId,
            @PathVariable long trainingId,
            @CurrentUserId Long requesterId) {

        List<TrainingAbsence> trainingAbsences = trainingAbsenceService.getTrainingAbsences(
                institutionId, trainingId, requesterId);
        
        List<TrainingAbsenceDto> trainingAbsenceDtos = trainingAbsences.stream()
                .map(TrainingAbsenceDto::fromModel)
                .toList();
        
        return ResponseEntity.ok(trainingAbsenceDtos);
    }
}
