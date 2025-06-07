package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationDto;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;
import ar.edu.itba.pf.statis.user.User;
import ar.edu.itba.pf.statis.user.UserService;
import ar.edu.itba.pf.statis.user.exception.UserNotFoundException;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** InvitationController */
@RestController
@RequestMapping("/invitations")
public class InvitationController {

    private final UserService userService;
    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService, UserService userService) {
        this.invitationService = invitationService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Slice<InvitationDto>> getInvitations(
            @AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute InvitationQuery query, Pageable pageable) {
        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        Slice<Invitation> invitations = invitationService.findInvitations(query, user.getId(), pageable);
        Slice<InvitationDto> invitationDtos = invitations.map(InvitationDto::fromModel);

        return ResponseEntity.ok(invitationDtos);
    }

    @PostMapping
    public ResponseEntity<InvitationDto> createInvitation(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateInvitationRequest request) {

        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        Invitation invitation = invitationService.createInvitation(request, user.getId());
        InvitationDto invitationDto = InvitationDto.fromModel(invitation);

        return ResponseEntity.created(invitationDto.getUrl()).body(invitationDto);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> getInvitation(
            @AuthenticationPrincipal Jwt jwt, @PathVariable long id) {

        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        return invitationService
                .getInvitationById(id, user.getId())
                .map(InvitationDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> updateInvitation(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long id,
            @Valid @RequestBody UpdateInvitationRequest request) {

        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        Invitation invitation = invitationService.updateInvitation(id, request, user.getId());
        InvitationDto invitationDto = InvitationDto.fromModel(invitation);

        return ResponseEntity.ok(invitationDto);
    }

    @PatchMapping("/{id:\\d+}/delete")
    public ResponseEntity<Void> deleteInvitation(
            @AuthenticationPrincipal Jwt jwt, @PathVariable long id) {

        String sub = jwt.getSubject();
        User user = userService.getUserBySub(sub).orElseThrow(() -> new UserNotFoundException(sub));

        invitationService.deleteInvitation(id, user.getId());

        return ResponseEntity.noContent().build();
    }
}
