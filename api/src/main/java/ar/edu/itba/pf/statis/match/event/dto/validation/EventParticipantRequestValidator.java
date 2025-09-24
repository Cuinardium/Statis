package ar.edu.itba.pf.statis.match.event.dto.validation;

import ar.edu.itba.pf.statis.match.event.dto.CreateEventParticipantRequest;
import ar.edu.itba.pf.statis.match.event.enums.ParticipantSide;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class EventParticipantRequestValidator
        implements ConstraintValidator<ValidEventParticipantRequest, CreateEventParticipantRequest> {
    @Override
    public boolean isValid(
            CreateEventParticipantRequest value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // @NotNull should handle nulls
        }
        ParticipantSide side = value.getSide();
        Long userId = value.getUserId();
        Integer opponentShirtNumber = value.getOpponentShirtNumber();

        if (side == null) {
            return true; // @NotNull on side will handle this
        }

        boolean valid = true;
        if (side == ParticipantSide.OPPONENT) {
            valid = (userId == null) && (opponentShirtNumber != null && opponentShirtNumber > 0);
        } else if (side == ParticipantSide.OURS) {
            valid = (userId != null && userId > 0) && (opponentShirtNumber == null);
        }
        return valid;
    }
}
