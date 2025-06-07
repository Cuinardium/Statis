
package ar.edu.itba.pf.statis.institution.membership.dto;

import ar.edu.itba.pf.statis.institution.membership.InstitutionMember;
import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * InstitutionMemberDto
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionMemberDto {

    private long institutionId;
    private long userId;
    private InstitutionRole role;

    public static InstitutionMemberDto fromModel(InstitutionMember model) {
        return new InstitutionMemberDto(
            model.getInstitution().getId(),
            model.getUser().getId(),
            model.getRole()
        );
    }
}
