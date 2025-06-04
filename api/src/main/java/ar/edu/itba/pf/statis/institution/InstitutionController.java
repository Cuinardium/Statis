package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.InstitutionDto;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.exception.AlreadyInInstitutionException;
import ar.edu.itba.pf.statis.institution.exception.InstitutionNotFoundException;
import ar.edu.itba.pf.statis.institution.exception.NotInstitutionAdminException;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.dto.UserDto;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    private final UserService userService;

    public InstitutionController(InstitutionService institutionService, UserService userService) {
        this.institutionService = institutionService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<InstitutionDto> createInstitution(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateInstitutionRequest request)
            throws UserNotFoundException, AlreadyInInstitutionException {
        String sub = jwt.getSubject();
        UserDto user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        InstitutionDto institution = institutionService.createInstitution(request, user.getId());

        return ResponseEntity.created(institution.getUrl()).body(institution);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<InstitutionDto> getInstitution(@PathVariable long id) {
        return institutionService
                .getInstitutionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id:\\d+}")
    public ResponseEntity<InstitutionDto> updateInstitution(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long id,
            @Valid @RequestBody UpdateInstitutionRequest request)
            throws InstitutionNotFoundException,
            NotInstitutionAdminException,
            UserNotFoundException {

        String sub = jwt.getSubject();
        UserDto user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        InstitutionDto institutionDto = institutionService.updateInstitution(id, request, user.getId());

        return ResponseEntity.ok(institutionDto);
    }
}
