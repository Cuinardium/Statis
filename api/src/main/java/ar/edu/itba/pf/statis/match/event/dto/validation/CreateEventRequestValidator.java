package ar.edu.itba.pf.statis.match.event.dto.validation;

import ar.edu.itba.pf.statis.match.event.dto.CreateEventParticipantRequest;
import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;
import ar.edu.itba.pf.statis.match.event.enums.*;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class CreateEventRequestValidator
        implements ConstraintValidator<ValidCreateEventRequest, CreateEventRequest> {

    @Override
    public boolean isValid(CreateEventRequest value, ConstraintValidatorContext context) {
        if (value == null || value.getKind() == null) {
            return true; // Use @NotNull on the DTO fields for this
        }

        EventKind kind = value.getKind();
        Set<CreateEventParticipantRequest> participants = value.getParticipants();

        return switch (kind) {
            case SHOT -> validateShot(value, participants, context);
            case SANCTION -> validateSanction(value, participants, context);
            case FOUL -> validateFoul(value, participants, context);
            case SUBSTITUTION -> validateSubstitution(participants, context);
            case TURNOVER -> validateTurnover(value, participants, context);
            case TIMEOUT -> validateTimeout(value, context);
            case ONE_V_ONE -> validateOneVOne(value, participants, context);
            case BLOCK -> validateBlock(value, participants, context);
            default -> {
                addViolation(context, "kind", "Unsupported event kind: " + kind);
                yield false;
            }
        };
    }

    private boolean validateShot(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {

        boolean valid = true;
        valid &=
                validateRequiredProperty(
                        value.getShotResult(),
                        "shotResult",
                        "SHOT event must have shotResult",
                        context);
        valid &=
                validateRequiredProperty(
                        value.getShotZone(), "shotZone", "SHOT event must have shotZone", context);
        valid &=
                validateRequiredProperty(
                        value.getShotConverted(),
                        "shotConverted",
                        "SHOT event must have shotConverted",
                        context);

        valid &= validateTwoOpposingParticipants(participants, "SHOT", context);
        return valid;
    }

    private boolean validateSanction(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {

        boolean valid = true;
        valid &=
                validateRequiredProperty(
                        value.getSanction(),
                        "sanction",
                        "SANCTION event must have sanction",
                        context);

        valid &= validateSinglePrimaryParticipant(participants, "SANCTION", context);
        return valid;
    }

    private boolean validateFoul(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {

        FoulType foulType = value.getFoulType();
        if (!validateRequiredProperty(
                foulType, "foulType", "FOUL event must have foulType", context)) {
            return false;
        }

        return switch (foulType) {
            case WALKING, DOUBLE_DRIBBLE, FOOT, THREE_SECONDS, STEP_IN ->
                    validateSinglePrimaryParticipant(participants, "FOUL (simple)", context);

            case FOUL, ATTACK_FOUL, PENALTY ->
                    validateTwoOpposingParticipants(participants, "FOUL (complex)", context);

            case PASSIVE ->
                    validateRequiredProperty(
                            value.getSide(),
                            "side",
                            "FOUL (PASSIVE) event must have a side",
                            context);
        };
    }

    private boolean validateSubstitution(
            Set<CreateEventParticipantRequest> participants, ConstraintValidatorContext context) {
        return validateTwoSameSideParticipants(participants, "SUBSTITUTION", context);
    }

    private boolean validateTurnover(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {

        TurnoverReason reason = value.getTurnoverReason();
        if (!validateRequiredProperty(
                reason, "turnoverReason", "TURNOVER event must have turnoverReason", context)) {
            return false;
        }

        return switch (reason) {
            case BAD_CONTROL, BAD_PASS ->
                    validateSinglePrimaryParticipant(participants, "TURNOVER (simple)", context);
            case BALL_STEAL ->
                    validateTwoOpposingParticipants(participants, "TURNOVER (complex)", context);
        };
    }

    private boolean validateTimeout(CreateEventRequest value, ConstraintValidatorContext context) {
        return validateRequiredProperty(
                value.getSide(), "side", "TIMEOUT event must have side", context);
    }

    // --- REUSABLE HELPER METHODS ---

    /** Validates that a property is not null, adding a violation if it is. */
    private boolean validateRequiredProperty(
            Object property,
            String propertyName,
            String message,
            ConstraintValidatorContext context) {
        if (property == null) {
            addViolation(context, propertyName, message);
            return false;
        }
        return true;
    }

    /**
     * Validates logic for events with exactly one participant who must be PRIMARY. (e.g., SANCTION,
     * simple FOUL, simple TURNOVER)
     */
    private boolean validateSinglePrimaryParticipant(
            Set<CreateEventParticipantRequest> participants,
            String eventType,
            ConstraintValidatorContext context) {
        if (participants == null || participants.size() != 1) {
            addViolation(
                    context, "participants", eventType + " event must have exactly 1 participant");
            return false;
        }
        CreateEventParticipantRequest p = participants.iterator().next();
        if (p.getRole() != ParticipantRole.PRIMARY) {
            addViolation(context, "participants", eventType + " event participant must be PRIMARY");
            return false;
        }
        return true;
    }

    /**
     * Validates logic for events with two participants from opposing sides, one PRIMARY and one
     * SECONDARY. (e.g., SHOT, complex FOUL, complex TURNOVER)
     */
    private boolean validateTwoOpposingParticipants(
            Set<CreateEventParticipantRequest> participants,
            String eventType,
            ConstraintValidatorContext context) {
        if (participants == null || participants.size() != 2) {
            addViolation(
                    context, "participants", eventType + " event must have exactly 2 participants");
            return false; // Stop here if size is wrong
        }

        boolean hasOurs = false, hasTheirs = false, hasPrimary = false, hasSecondary = false;
        for (CreateEventParticipantRequest p : participants) {
            if (p.getSide() == Side.OURS) hasOurs = true;
            if (p.getSide() == Side.OPPONENT) hasTheirs = true;
            if (p.getRole() == ParticipantRole.PRIMARY) hasPrimary = true;
            if (p.getRole() == ParticipantRole.SECONDARY) hasSecondary = true;
        }

        boolean valid = true;
        if (!hasOurs || !hasTheirs) {
            addViolation(
                    context,
                    "participants",
                    eventType + " event must have one OURS and one OPPONENT participant");
            valid = false;
        }
        if (!hasPrimary || !hasSecondary) {
            addViolation(
                    context,
                    "participants",
                    eventType + " event must have one PRIMARY and one SECONDARY participant");
            valid = false;
        }
        return valid;
    }

    private boolean validateOneVOne(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {
        boolean valid = true;
        valid &=
                validateRequiredProperty(
                        value.getActionSuccessful(),
                        "actionSuccessful",
                        "ONE_V_ONE event must have actionSuccessful",
                        context);
        valid &= validateTwoOpposingParticipants(participants, "ONE_V_ONE", context);
        return valid;
    }

    private boolean validateBlock(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {

        boolean valid = true;
        valid &=
                validateRequiredProperty(
                        value.getActionSuccessful(),
                        "actionSuccessful",
                        "BLOCK event must have actionSuccessful",
                        context);
        valid &= validateTwoOpposingParticipants(participants, "BLOCK", context);
        return valid;
    }

    /**
     * Validates logic for events with two participants from the *same* side, one PRIMARY and one
     * SECONDARY. (e.g., SUBSTITUTION)
     */
    private boolean validateTwoSameSideParticipants(
            Set<CreateEventParticipantRequest> participants,
            String eventType,
            ConstraintValidatorContext context) {
        if (participants == null || participants.size() != 2) {
            addViolation(context, "participants", eventType + " must have exactly 2 participants");
            return false; // Stop here
        }

        CreateEventParticipantRequest[] arr =
                participants.toArray(new CreateEventParticipantRequest[0]);
        if (arr[0].getSide() == null || arr[0].getSide() != arr[1].getSide()) {
            addViolation(
                    context,
                    "participants",
                    eventType + " participants must be from the same side");
            return false; // Stop here if sides are different or null
        }

        boolean hasPrimary = false, hasSecondary = false;
        for (CreateEventParticipantRequest p : participants) {
            if (p.getRole() == ParticipantRole.PRIMARY) hasPrimary = true;
            if (p.getRole() == ParticipantRole.SECONDARY) hasSecondary = true;
        }

        if (!hasPrimary || !hasSecondary) {
            addViolation(
                    context,
                    "participants",
                    eventType + " must have one PRIMARY and one SECONDARY participant");
            return false;
        }
        return true;
    }

    /** Centralized helper to build and add a constraint violation. */
    private void addViolation(
            ConstraintValidatorContext context, String propertyName, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(propertyName)
                .addConstraintViolation();
    }
}
