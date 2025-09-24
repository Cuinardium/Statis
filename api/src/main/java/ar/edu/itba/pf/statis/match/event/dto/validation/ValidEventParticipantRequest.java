package ar.edu.itba.pf.statis.match.event.dto.validation;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = EventParticipantRequestValidator.class)
@Target({ TYPE })
@Retention(RUNTIME)
public @interface ValidEventParticipantRequest {
    String message() default "Invalid event participant request: for OPPONENT only opponentShirtNumber must be set"
            + " and valid, for OURS only userId must be set and valid.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
