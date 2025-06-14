
package ar.edu.itba.pf.statis.invitation.dto;

import ar.edu.itba.pf.statis.invitation.dto.validation.AtLeastOnePresent;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * InvitationQuery
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@AtLeastOnePresent
public class InvitationQuery {

    @Positive(message = "User ID must be positive")
    private Long userId;

    @Positive(message = "Institution ID must be positive")
    private Long institutionId;
}
