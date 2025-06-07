package ar.edu.itba.pf.statis.common.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ValidationExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ValidationExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult()
                .getFieldErrors()
                .forEach(
                        err -> {
                            errors.put(err.getField(), err.getDefaultMessage());
                        });

        logger.info("Validation errors occurred: {}", errors);

        ErrorDto error = new ErrorDto("VALIDATION_ERROR", "One or more fields have invalid values.", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler({ HttpMessageNotReadableException.class })
    public ResponseEntity<ErrorDto> handleConversionErrors(Exception ex) {
        logger.info("Conversion error: {}", ex.getMessage());

        String fieldErrorMsg = "Invalid value in request body. Check that enum values are correct.";
        Throwable cause = ex.getCause();

        if (cause != null
                && cause.getMessage() != null
                && cause.getMessage().contains("InvitationStatus")) {
            fieldErrorMsg = "Field 'status' must be one of: PENDING, ACCEPTED, DECLINED";
        }

        ErrorDto error = new ErrorDto("BAD_REQUEST", fieldErrorMsg);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
