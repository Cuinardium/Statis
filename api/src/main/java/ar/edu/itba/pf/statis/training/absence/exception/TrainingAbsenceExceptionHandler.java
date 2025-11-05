package ar.edu.itba.pf.statis.training.absence.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class TrainingAbsenceExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(TrainingAbsenceExceptionHandler.class);

    @ExceptionHandler(AlreadyAbsentException.class)
    public ResponseEntity<ErrorDto> handleAlreadyAbsent(AlreadyAbsentException ex) {
        logger.info("Training absence creation failed: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("ALREADY_ABSENT", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}