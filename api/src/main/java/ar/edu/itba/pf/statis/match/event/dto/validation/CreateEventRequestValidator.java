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

        context.disableDefaultConstraintViolation();

        return switch (kind) {
            case SHOT -> validateShot(value, participants, context);
            case SANCTION -> validateSanction(value, participants, context);
            case FOUL -> validateFoul(value, participants, context);
            case SUBSTITUTION -> validateSubstitution(participants, context);
            case TURNOVER -> validateTurnover(value, participants, context);
            case TIMEOUT, THROW_IN -> true;
            default -> false;
        };
    }

    private boolean validateShot(
            CreateEventRequest value,
            Set<CreateEventParticipantRequest> participants,
            ConstraintValidatorContext context) {
        boolean valid = true;

        // Validate required shot fields
        if (value.getShotResult() == null) {
            context.buildConstraintViolationWithTemplate("SHOT event must have shotResult")
                    .addPropertyNode("shotResult")
                    .addConstraintViolation();
            valid = false;
        }
        if (value.getShotZone() == null) {
            context.buildConstraintViolationWithTemplate("SHOT event must have shotZone")
                    .addPropertyNode("shotZone")
                    .addConstraintViolation();
            valid = false;
        }
        if (value.getShotConverted() == null) {
            context.buildConstraintViolationWithTemplate("SHOT event must have shotConverted")
                    .addPropertyNode("shotConverted")
                    .addConstraintViolation();
            valid = false;
        }

        // Validate participants count
        if (participants == null || participants.size() != 2) {
            context.buildConstraintViolationWithTemplate(
                    "SHOT event must have exactly 2 participants")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        // Validate participant roles and sides
        boolean hasOurs = false, hasTheirs = false, hasPrimary = false, hasSecondary = false;
        for (CreateEventParticipantRequest p : participants) {
            if (p.getSide() == ParticipantSide.OURS) {
                hasOurs = true;
            }
            if (p.getSide() == ParticipantSide.OPPONENT) {
                hasTheirs = true;
            }
            if (p.getRole() == ParticipantRole.PRIMARY) {
                hasPrimary = true;
            }
            if (p.getRole() == ParticipantRole.SECONDARY) {
                hasSecondary = true;
            }
        }

        if (!hasOurs || !hasTheirs) {
            context.buildConstraintViolationWithTemplate(
                    "SHOT event must have one OURS and one OPPONENT participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            valid = false;
        }
        if (!hasPrimary || !hasSecondary) {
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

        // Validate required sanction field
        if (value.getSanction() == null) {

            context.buildConstraintViolationWithTemplate("SANCTION event must have sanction")
                    .addPropertyNode("sanction")
                    .addConstraintViolation();
            valid = false;
        }

        // Validate participants count
        if (participants == null || participants.size() != 1) {
            context.buildConstraintViolationWithTemplate(
                    "SANCTION event must have exactly 1 participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        // Validate participant role
        CreateEventParticipantRequest p = participants.iterator().next();
        if (p.getRole() != ParticipantRole.PRIMARY) {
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

            context.buildConstraintViolationWithTemplate("FOUL event must have foulType")
                    .addPropertyNode("foulType")
                    .addConstraintViolation();
            return false;
        }

        switch (foulType) {
            case WALKING, DOUBLE_DRIBBLE, FOOT, THREE_SECONDS -> {
                // Validate participants count
                if (participants == null || participants.size() != 1) {

                    context.buildConstraintViolationWithTemplate(
                            "FOUL (simple) must have exactly 1 participant")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    return false;
                }

                // Validate participant role
                CreateEventParticipantRequest p = participants.iterator().next();
                if (p.getRole() != ParticipantRole.PRIMARY) {

                    context.buildConstraintViolationWithTemplate(
                            "FOUL (simple) participant must be PRIMARY")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    valid = false;
                }
            }
            case FOUL, PENALTY -> {
                // Validate participants count
                if (participants == null || participants.size() != 2) {

                    context.buildConstraintViolationWithTemplate(
                            "FOUL/penalty must have exactly 2 participants")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    return false;
                }

                // Validate participant roles and sides
                boolean hasOurs = false,
                        hasTheirs = false,
                        hasPrimary = false,
                        hasSecondary = false;
                for (CreateEventParticipantRequest p : participants) {
                    if (p.getSide() == ParticipantSide.OURS) {
                        hasOurs = true;
                    }
                    if (p.getSide() == ParticipantSide.OPPONENT) {
                        hasTheirs = true;
                    }
                    if (p.getRole() == ParticipantRole.PRIMARY) {
                        hasPrimary = true;
                    }
                    if (p.getRole() == ParticipantRole.SECONDARY) {
                        hasSecondary = true;
                    }
                }

                if (!hasOurs || !hasTheirs) {

                    context.buildConstraintViolationWithTemplate(
                            "FOUL/penalty must have one OURS and one OPPONENT participant")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    valid = false;
                }
                if (!hasPrimary || !hasSecondary) {

                    context.buildConstraintViolationWithTemplate(
                            "FOUL/penalty must have one PRIMARY and one SECONDARY"
                                    + " participant")
                            .addPropertyNode("participants")
                            .addConstraintViolation();
                    valid = false;
                }
            }
            case PASSIVE -> {
                // TODO: implement if needed
                return true;
            }
        }

        return valid;
    }

    private boolean validateSubstitution(
            Set<CreateEventParticipantRequest> participants, ConstraintValidatorContext context) {
        // Validate participants count
        if (participants == null || participants.size() != 2) {
            context.buildConstraintViolationWithTemplate(
                    "SUBSTITUTION must have exactly 2 participants")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        // Validate both participants are from the same side
        CreateEventParticipantRequest[] arr = participants.toArray(new CreateEventParticipantRequest[0]);
        if (arr[0].getSide() != arr[1].getSide()) {

            context.buildConstraintViolationWithTemplate(
                    "SUBSTITUTION participants must be from the same side")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        // Validate participant roles
        boolean hasPrimary = false, hasSecondary = false;
        for (CreateEventParticipantRequest p : participants) {
            if (p.getRole() == ParticipantRole.PRIMARY) {
                hasPrimary = true;
            }
            if (p.getRole() == ParticipantRole.SECONDARY) {
                hasSecondary = true;
            }
        }

        if (!hasPrimary || !hasSecondary) {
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

        // Validate required turnover reason
        if (value.getTurnoverReason() == null) {

            context.buildConstraintViolationWithTemplate("TURNOVER event must have turnoverReason")
                    .addPropertyNode("turnoverReason")
                    .addConstraintViolation();
            valid = false;
        }

        // Validate participants count
        if (participants == null || participants.size() != 1) {
            context.buildConstraintViolationWithTemplate(
                    "TURNOVER event must have exactly 1 participant")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            return false;
        }

        // Validate participant role
        CreateEventParticipantRequest p = participants.iterator().next();
        if (p.getRole() != ParticipantRole.PRIMARY) {
            context.buildConstraintViolationWithTemplate(
                    "TURNOVER event participant must be PRIMARY")
                    .addPropertyNode("participants")
                    .addConstraintViolation();
            valid = false;
        }

        return valid;
    }
}
