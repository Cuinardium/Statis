
package ar.edu.itba.pf.statis.invitation.dto;

import ar.edu.itba.pf.statis.invitation.dto.validation.AtLeastOnePresent;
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

    private long userId;
    private long institutionId;
}
