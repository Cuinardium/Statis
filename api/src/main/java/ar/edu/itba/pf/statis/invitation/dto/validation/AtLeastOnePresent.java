package ar.edu.itba.pf.statis.invitation.dto.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AtLeastOnePresentValidator.class)
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface AtLeastOnePresent {
    String message() default "At least one of userId or institutionId must be present.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
