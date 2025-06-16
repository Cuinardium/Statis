package ar.edu.itba.pf.statis.invitation.exception;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** InvitationExceptionHandler */
@RestControllerAdvice
public class InvitationExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(InvitationExceptionHandler.class);

    @ExceptionHandler(InvitationNotFoundException.class)
    public ResponseEntity<ErrorDto> handleInvitationNotFound(InvitationNotFoundException ex) {
        logger.info("Invitation not found: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("INVITATION_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(NotInviteeException.class)
    public ResponseEntity<ErrorDto> handleNotInvitee(NotInviteeException ex) {
        logger.info("User is not the invitee: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("NOT_INVITEE", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(NotPendingException.class)
    public ResponseEntity<ErrorDto> handleNotPending(NotPendingException ex) {
        logger.info("Invitation already accepted or rejected: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("NOT_PENDING", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(InvitationAlreadyExists.class)
    public ResponseEntity<ErrorDto> handleInvitationAlreadyExists(InvitationAlreadyExists ex) {
        logger.info("Invitation already exists: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("INVITATION_ALREADY_EXISTS", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}
