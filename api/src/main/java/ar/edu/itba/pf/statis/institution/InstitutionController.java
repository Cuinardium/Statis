package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.InstitutionDto;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;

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
@RequestMapping("/institutions")
public class InstitutionController {

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @PostMapping
    public ResponseEntity<InstitutionDto> createInstitution(
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateInstitutionRequest request) {

        Institution institution = institutionService.createInstitution(request, currentUserId);
        InstitutionDto institutionDto = InstitutionDto.fromModel(institution);

        return ResponseEntity.created(institutionDto.getUrl()).body(institutionDto);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<InstitutionDto> getInstitution(
            @CurrentUserId Long currentUserId, @PathVariable long id) {
        return institutionService
                .getInstitutionById(id, currentUserId)
                .map(InstitutionDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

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
