package ar.edu.itba.pf.statis.invitation.dto;

import ar.edu.itba.pf.statis.invitation.Invitation;
import ar.edu.itba.pf.statis.invitation.InvitationStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** InvitationDto */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvitationDto {

    private long id;
    private long inviteeId;
    private String inviteeEmail;
    private long institutionId;
    private InvitationStatus status;
    private String institutionName;

    // Link
    private URI url;

    public static InvitationDto fromModel(Invitation invitation) {
        URI url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/invitations/{id}")
                .buildAndExpand(invitation.getId())
                .toUri();

        return new InvitationDto(
                invitation.getId(),
                invitation.getInvitedUser().getId(),
                invitation.getInvitedUser().getEmail(),
                invitation.getInstitution().getId(),
                invitation.getStatus(),
                invitation.getInstitution().getName(),
                url);
    }
}
