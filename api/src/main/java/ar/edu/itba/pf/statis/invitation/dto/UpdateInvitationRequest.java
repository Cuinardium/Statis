package ar.edu.itba.pf.statis.invitation.dto;

import ar.edu.itba.pf.statis.invitation.InvitationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** UpdateInvitationRequest */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateInvitationRequest {

    @NotNull
    private InvitationStatus status;
}
