package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationDto;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.dto.UserDto;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/** InvitationController */
@Controller
@RequestMapping("/invitations")
public class InvitationController {

    private final UserService userService;
    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService, UserService userService) {
        this.invitationService = invitationService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<InvitationDto>> getInvitations(
            @AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute InvitationQuery query) {
        String sub = jwt.getSubject();
        UserDto user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        List<InvitationDto> invitations = invitationService.findInvitations(query, user.getId());

        return ResponseEntity.ok(invitations);
    }

    @PostMapping
    public ResponseEntity<InvitationDto> createInvitation(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateInvitationRequest request) {

        String sub = jwt.getSubject();
        UserDto user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        InvitationDto invitation = invitationService.createInvitation(request, user.getId());

        return ResponseEntity.created(invitation.getUrl()).body(invitation);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> getInvitation(
            @AuthenticationPrincipal Jwt jwt, @PathVariable long id) {

        String sub = jwt.getSubject();
        UserDto user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        return invitationService
                .getInvitationById(id, user.getId())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> updateInvitation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long id,
            @Valid @RequestBody UpdateInvitationRequest request) {

        String sub = jwt.getSubject();
        UserDto user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        InvitationDto invitation = invitationService.updateInvitation(id, request, user.getId());

        return ResponseEntity.ok(invitation);
    }

    @PatchMapping("/{id:\\d+}/delete")
    public ResponseEntity<Void> deleteInvitation(
            @AuthenticationPrincipal Jwt jwt, @PathVariable long id) {

        String sub = jwt.getSubject();
        UserDto user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        invitationService.deleteInvitation(id, user.getId());

        return ResponseEntity.noContent().build();
    }
}
