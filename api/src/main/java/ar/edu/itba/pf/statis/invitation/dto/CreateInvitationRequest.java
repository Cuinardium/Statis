package ar.edu.itba.pf.statis.invitation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CreateInvitationRequest */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateInvitationRequest {

    @NotBlank(message = "Invitee email cannot be blank")
    private String inviteeEmail;

    private long institutionId;
}
