
package ar.edu.itba.pf.statis.institution.membership.dto;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UpdateInstitutionMemberRequest
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateInstitutionMemberRequest {
    @NotNull
    private InstitutionRole role;
}
