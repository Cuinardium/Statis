package ar.edu.itba.pf.statis.team.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

/** TeamExceptionHandler */
@RestControllerAdvice
public class TeamExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(TeamExceptionHandler.class);

    @ExceptionHandler(TeamAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> handleTeamAlreadyExistsException(TeamAlreadyExistsException e) {

        logger.info("Team already exists: {}", e.getMessage());
        
        ErrorDto errorDto = new ErrorDto("TEAM_ALREADY_EXISTS", e.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto);
    }

    @ExceptionHandler(TeamNotFoundException.class)
    public ResponseEntity<ErrorDto> handleTeamNotFoundException(TeamNotFoundException e) {

        logger.info("Team not found: {}", e.getMessage());
        
        ErrorDto errorDto = new ErrorDto("TEAM_NOT_FOUND", e.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
    }
}
