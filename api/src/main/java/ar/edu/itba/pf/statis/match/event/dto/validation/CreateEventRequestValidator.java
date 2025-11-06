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
        if (value == null) {
            return true;
        }

        EventKind kind = value.getKind();
        Set<CreateEventParticipantRequest> participants = value.getParticipants();

        if (kind == null) {
            return true;
        }

        return switch (kind) {
            case SHOT -> validateShot(value, participants, context);
            case SANCTION -> validateSanction(value, participants, context);
            case FOUL -> validateFoul(value, participants, context);
            case SUBSTITUTION -> validateSubstitution(participants, context);
            case TURNOVER -> validateTurnover(value, participants, context);
            case TIMEOUT -> validateSide(kind, value, context);
            default -> {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Unsupported event kind: " + kind)
                        .addConstraintViolation();
                yield false;
            }
        };
    }

    private boolean validateSide(
            EventKind kind, CreateEventRequest value, ConstraintValidatorContext context) {
        if (value.getSide() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(kind + " event must have side")
                    .addPropertyNode("side")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }

    private boolean validateShot(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {
        boolean valid = true;

        if (value.getShotResult() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("SHOT event must have shotResult")
                    .addPropertyNode("shotResult")
                    .addConstraintViolation();
            valid = false;
        }
        if (value.getShotZone() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("SHOT event must have shotZone")
                    .addPropertyNode("shotZone")
                    .addConstraintViolation();
            valid = false;
        }
        if (value.getShotConverted() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("SHOT event must have shotConverted")
                    .addPropertyNode("shotConverted")
                    .addConstraintViolation();
            valid = false;
        }

        if (participants == null || participants.size() != 2) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SHOT event must have exactly 2 participants")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        boolean hasOurs = false, hasTheirs = false, hasPrimary = false, hasSecondary = false;
        for (CreateEventParticipantRequest p : participants) {
            if (p.getSide() == Side.OURS)
                hasOurs = true;
            if (p.getSide() == Side.OPPONENT)
                hasTheirs = true;
            if (p.getRole() == ParticipantRole.PRIMARY)
                hasPrimary = true;
            if (p.getRole() == ParticipantRole.SECONDARY)
                hasSecondary = true;
        }

        if (!hasOurs || !hasTheirs) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SHOT event must have one OURS and one OPPONENT participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            valid = false;
        }
        if (!hasPrimary || !hasSecondary) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SHOT event must have one PRIMARY and one SECONDARY participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            valid = false;
        }

        return valid;
    }

    private boolean validateSanction(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {
        boolean valid = true;

        if (value.getSanction() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("SANCTION event must have sanction")
                    .addPropertyNode("sanction")
                    .addConstraintViolation();
            valid = false;
        }

        if (participants == null || participants.size() != 1) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SANCTION event must have exactly 1 participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        CreateEventParticipantRequest p = participants.iterator().next();
        if (p.getRole() != ParticipantRole.PRIMARY) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SANCTION event participant must be PRIMARY")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            valid = false;
        }

        return valid;
    }

    private boolean validateFoul(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {
        boolean valid = true;

        FoulType foulType = value.getFoulType();
        if (foulType == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("FOUL event must have foulType")
                    .addPropertyNode("foulType")
                    .addConstraintViolation();
            return false;
        }

        switch (foulType) {
            case WALKING, DOUBLE_DRIBBLE, FOOT, THREE_SECONDS, STEP_IN -> {
                if (participants == null || participants.size() != 1) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(
                            "FOUL (simple) must have exactly 1 participant")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    return false;
                }

                CreateEventParticipantRequest p = participants.iterator().next();
                if (p.getRole() != ParticipantRole.PRIMARY) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(
                            "FOUL (simple) participant must be PRIMARY")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    valid = false;
                }
            }
            case FOUL, ATTACK_FOUL, PENALTY -> {
                if (participants == null || participants.size() != 2) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(
                            "FOUL (complex) must have exactly 2 participants")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    return false;
                }

                boolean hasOurs = false,
                        hasTheirs = false,
                        hasPrimary = false,
                        hasSecondary = false;
                for (CreateEventParticipantRequest p : participants) {
                    if (p.getSide() == Side.OURS)
                        hasOurs = true;
                    if (p.getSide() == Side.OPPONENT)
                        hasTheirs = true;
                    if (p.getRole() == ParticipantRole.PRIMARY)
                        hasPrimary = true;
                    if (p.getRole() == ParticipantRole.SECONDARY)
                        hasSecondary = true;
                }

                if (!hasOurs || !hasTheirs) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(
                            "FOUL (complex) must have one OURS and one OPPONENT"
                                    + " participant")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    valid = false;
                }
                if (!hasPrimary || !hasSecondary) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(
                            "FOUL (complex) must have one PRIMARY and one SECONDARY"
                                    + " participant")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    valid = false;
                }
            }
            case PASSIVE -> {
                if (value.getSide() == null) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate(
                            "FOUL (team) must ahve a SIDE specified")
                            .addPropertyNode("side")
                            .addConstraintViolation();

                    valid = false;
                }
            }
        }

        return valid;
    }

    private boolean validateSubstitution(
            Set<CreateEventParticipantRequest> participants, ConstraintValidatorContext context) {
        if (participants == null || participants.size() != 2) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SUBSTITUTION must have exactly 2 participants")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        CreateEventParticipantRequest[] arr = participants.toArray(new CreateEventParticipantRequest[0]);
        if (arr[0].getSide() != arr[1].getSide()) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SUBSTITUTION participants must be from the same side")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        boolean hasPrimary = false, hasSecondary = false;
        for (CreateEventParticipantRequest p : participants) {
            if (p.getRole() == ParticipantRole.PRIMARY)
                hasPrimary = true;
            if (p.getRole() == ParticipantRole.SECONDARY)
                hasSecondary = true;
        }

        if (!hasPrimary || !hasSecondary) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "SUBSTITUTION must have one PRIMARY and one SECONDARY participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }

    private boolean validateTurnover(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {
        boolean valid = true;

        if (value.getTurnoverReason() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("TURNOVER event must have turnoverReason")
                    .addPropertyNode("turnoverReason")
                    .addConstraintViolation();
            valid = false;
        }

        if (participants == null || participants.size() != 1) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "TURNOVER event must have exactly 1 participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        CreateEventParticipantRequest p = participants.iterator().next();
        if (p.getRole() != ParticipantRole.PRIMARY) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "TURNOVER event participant must be PRIMARY")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            valid = false;
        }

        return valid;
    }
}
