package ar.edu.itba.pf.statis.training;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.training.dto.TrainingDto;
import ar.edu.itba.pf.statis.training.dto.TrainingQuery;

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
import org.springframework.web.bind.annotation.*;

@RestController
@SecurityRequirement(name = "accessTokenAuth")
@Tag(name = "Trainings", description = "Training management")
@RequestMapping("/institutions/{institutionId:\\d+}/trainings")
public class TrainingController {

    private final TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @GetMapping
    @Operation(summary = "Get future trainings", description = "Retrieves future trainings within an institution with optional team filtering")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Trainings retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Institution not found"),
            @ApiResponse(responseCode = "403", description = "User is not an admin of the institution"),
            @ApiResponse(responseCode = "404", description = "Team not found")
    })
    public ResponseEntity<Slice<TrainingDto>> getTrainings(
            @PathVariable long institutionId,
            @CurrentUserId Long requesterId,
            @Valid @ParameterObject TrainingQuery query,
            @ParameterObject Pageable pageable) {

        Slice<Training> trainings = trainingService.findTrainings(institutionId, query, pageable, requesterId);
        Slice<TrainingDto> trainingDtos = trainings.map(TrainingDto::fromModel);
        return ResponseEntity.ok(trainingDtos);
    }
}
