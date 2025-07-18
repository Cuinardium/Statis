package ar.edu.itba.pf.statis.match.exception;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MatchExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(MatchExceptionHandler.class);

    @ExceptionHandler(MatchNotFoundException.class)
    public ResponseEntity<ErrorDto> handleMatchNotFoundException(MatchNotFoundException e) {

        logger.info("Match not found: {}", e.getMessage());
        
        ErrorDto errorDto = new ErrorDto("MATCH_NOT_FOUND", e.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
    }

    @ExceptionHandler(PastMatchModificationException.class)
    public ResponseEntity<ErrorDto> handlePastMatchModificationException(PastMatchModificationException e) {

        logger.info("Attempt to modify past match: {}", e.getMessage());
        
        ErrorDto errorDto = new ErrorDto("PAST_MATCH_MODIFICATION", e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }
}