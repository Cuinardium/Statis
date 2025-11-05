
package ar.edu.itba.pf.statis.training.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class TrainingExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(TrainingExceptionHandler.class);

    @ExceptionHandler(TrainingTemplateConflictException.class)
    public ResponseEntity<ErrorDto> handleTrainingTemplateConflict(TrainingTemplateConflictException ex) {
        logger.info("Training creation failed: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("TRAINING_TEMPLATE_CONFLICT", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(TrainingTemplateNotFoundException.class)
    public ResponseEntity<ErrorDto> handleTrainingTemplateNotFound(TrainingTemplateNotFoundException ex) {
        logger.info("Training template not found: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("TRAINING_TEMPLATE_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(TrainingNotFoundException.class)
    public ResponseEntity<ErrorDto> handleTrainingNotFound(TrainingNotFoundException ex) {
        logger.info("Training not found: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("TRAINING_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

}
