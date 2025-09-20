package ar.edu.itba.pf.statis.match.assignment.exception;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AssignmentExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(AssignmentExceptionHandler.class);

    @ExceptionHandler(PlayerNotAssignedException.class)
    public ResponseEntity<ErrorDto> handlePlayerNotAssignedException(PlayerNotAssignedException ex) {
        logger.warn("Player not assigned exception: {}", ex.getMessage());
        ErrorDto error = new ErrorDto("PLAYER_NOT_ASSIGNED", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(PlayerAlreadyAssignedException.class)
    public ResponseEntity<ErrorDto> handlePlayerAlreadyAssignedException(PlayerAlreadyAssignedException ex) {
        logger.warn("Player already assigned exception: {}", ex.getMessage());
        ErrorDto error = new ErrorDto("PLAYER_ALREADY_ASSIGNED", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(PlayerNotTeamMemberException.class)
    public ResponseEntity<ErrorDto> handlePlayerNotTeamMemberException(PlayerNotTeamMemberException ex) {
        logger.warn("Player not team member exception: {}", ex.getMessage());
        ErrorDto error = new ErrorDto("PLAYER_NOT_TEAM_MEMBER", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MaxAssignedPlayersExceededException.class)
    public ResponseEntity<ErrorDto> handleMaxAssignedPlayersExceededException(MaxAssignedPlayersExceededException ex) {
        logger.warn("Max assigned players exceeded: {}", ex.getMessage());
        ErrorDto error = new ErrorDto("MAX_ASSIGNED_PLAYERS_EXCEEDED", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}
