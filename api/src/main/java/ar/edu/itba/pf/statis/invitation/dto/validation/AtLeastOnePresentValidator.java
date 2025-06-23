package ar.edu.itba.pf.statis.invitation.dto.validation;


import ar.edu.itba.pf.statis.invitation.dto.InvitationQuery;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AtLeastOnePresentValidator implements ConstraintValidator<AtLeastOnePresent, InvitationQuery> {

    @Override
    public boolean isValid(InvitationQuery value, ConstraintValidatorContext context) {
        // Chequea que al menos uno sea distinto de 0
        return value != null && (value.getUserId() != null || value.getInstitutionId() != null);
    }
}
