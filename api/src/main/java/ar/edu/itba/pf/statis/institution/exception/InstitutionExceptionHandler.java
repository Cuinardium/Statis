package ar.edu.itba.pf.statis.institution.exception;

import ar.edu.itba.pf.statis.common.exception.ErrorDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** InstitutionExceptionHandler */
@RestControllerAdvice
public class InstitutionExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(InstitutionExceptionHandler.class);

    @ExceptionHandler(AlreadyInInstitutionException.class)
    public ResponseEntity<ErrorDto> handleAlreadyInInstitution(AlreadyInInstitutionException ex) {

        logger.info("User already in institution: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("ALREADY_IN_INSTITUTION", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(InstitutionNotFoundException.class)
    public ResponseEntity<ErrorDto> handleInstitutionNotFound(InstitutionNotFoundException ex) {

        logger.info("Institution not found: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("INSTITUTION_NOT_FOUND", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(NotInstitutionAdminException.class)
    public ResponseEntity<ErrorDto> handleNotInstitutionAdmin(NotInstitutionAdminException ex) {

        logger.info("User is not an admin of the institution: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("NOT_INSTITUTION_ADMIN", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(NotInstitutionMemberException.class)
    public ResponseEntity<ErrorDto> handleNotInstitutionMember(NotInstitutionMemberException ex) {

        logger.info("User is not an member of the institution: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("NOT_INSTITUTION_MEMBER", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(NotInstitutionCreatorException.class)
    public ResponseEntity<ErrorDto> handleNotInstitutionCreator(NotInstitutionCreatorException ex) {

        logger.info("User is not the creator of the institution: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("NOT_INSTITUTION_CREATOR", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(ForbiddenRoleUpdateException.class)
    public ResponseEntity<ErrorDto> handleForbiddenRoleUpdate(ForbiddenRoleUpdateException ex) {

        logger.info("Role update is forbidden: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("FORBIDDEN_ROLE_UPDATE", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(ForbiddenMemberDeleteException.class)
    public ResponseEntity<ErrorDto> handleForbiddenMemberDelete(ForbiddenMemberDeleteException ex) {

        logger.info("Member deletion is forbidden: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("FORBIDDEN_MEMBER_DELETE", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(UserInTeamException.class)
    public ResponseEntity<ErrorDto> handleUserInTeam(UserInTeamException ex) {

        logger.info("User is in a team: {}", ex.getMessage());

        ErrorDto error = new ErrorDto("USER_IN_TEAM", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}
