package ar.edu.itba.pf.statis.invitation;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationDto;
import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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

    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @GetMapping
    public ResponseEntity<Slice<InvitationDto>> getInvitations(
            @CurrentUserId Long currentUserId,
            @Valid @ModelAttribute InvitationQuery query,
            Pageable pageable) {

        Slice<Invitation> invitations = invitationService.findInvitations(query, currentUserId, pageable);
        Slice<InvitationDto> invitationDtos = invitations.map(InvitationDto::fromModel);

        return ResponseEntity.ok(invitationDtos);
    }

    @PostMapping
    public ResponseEntity<InvitationDto> createInvitation(
            @CurrentUserId Long currentUserId,
            @Valid @RequestBody CreateInvitationRequest request) {

        Invitation invitation = invitationService.createInvitation(request, currentUserId);
        InvitationDto invitationDto = InvitationDto.fromModel(invitation);

        return ResponseEntity.created(invitationDto.getUrl()).body(invitationDto);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> getInvitation(
            @CurrentUserId Long currentUserId, @PathVariable long id) {

        return invitationService
                .getInvitationById(id, currentUserId)
                .map(InvitationDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id:\\d+}")
    public ResponseEntity<InvitationDto> updateInvitation(
            @CurrentUserId Long currentUserId,
            @PathVariable long id,
            @Valid @RequestBody UpdateInvitationRequest request) {

        Invitation invitation = invitationService.updateInvitation(id, request, currentUserId);
        InvitationDto invitationDto = InvitationDto.fromModel(invitation);

        return ResponseEntity.ok(invitationDto);
    }

    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> deleteInvitation(
            @CurrentUserId Long currentUserId, @PathVariable long id) {

        invitationService.deleteInvitation(id, currentUserId);

        return ResponseEntity.noContent().build();
    }
}
