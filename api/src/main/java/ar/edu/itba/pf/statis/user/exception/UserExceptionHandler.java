package ar.edu.itba.pf.statis.user.exception;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class UserExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(UserExceptionHandler.class);

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> handleUserAlreadyExists(UserAlreadyExistsException ex) {

        logger.info("User creation failed: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("USER_ALREADY_EXISTS", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorDto> handleUserNotFound(UserNotFoundException ex) {

        logger.info("User not found: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("USER_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(NotUserException.class)
    public ResponseEntity<ErrorDto> handleNotUser(NotUserException ex) {

        logger.info("Operation not allowed for user: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("NOT_USER", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(UserNotVerifiedException.class)
    public ResponseEntity<ErrorDto> handleUserNotVerified(UserNotVerifiedException ex) {

        logger.info("User not verified: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("USER_NOT_VERIFIED", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(InvalidIdTokenException.class)
    public ResponseEntity<ErrorDto> handleInvalidIdToken(InvalidIdTokenException ex) {

        logger.info("Invalid ID token: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("INVALID_ID_TOKEN", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
