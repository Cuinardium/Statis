package ar.edu.itba.pf.statis.team.membership.exception;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** TeamMemberExceptionHandler */
@RestControllerAdvice
public class TeamMemberExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(TeamMemberExceptionHandler.class);

    @ExceptionHandler(UserIsNotMemberException.class)
    public ResponseEntity<ErrorDto> handleUserIsNotMemberException(UserIsNotMemberException e) {
        logger.info("User has no member role: {}", e.getMessage());

        ErrorDto errorDto = new ErrorDto("USER_IS_NOT_MEMBER", e.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto);
    }

    @ExceptionHandler(UserAlreadyInTeamException.class)
    public ResponseEntity<ErrorDto> handleUserAlreadyInTeamException(UserAlreadyInTeamException e) {
        logger.info("User already in team: {}", e.getMessage());

        ErrorDto errorDto = new ErrorDto("USER_ALREADY_IN_TEAM", e.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorDto);
    }

    @ExceptionHandler(NotTeamMemberException.class)
    public ResponseEntity<ErrorDto> handleNotTeamMemberException(NotTeamMemberException e) {
        logger.info("User is not a team member: {}", e.getMessage());

        ErrorDto errorDto = new ErrorDto("NOT_TEAM_MEMBER", e.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorDto);
    }
}
