package ar.edu.itba.pf.statis.institution.exception;

/**
 * NotInstitutionAdminException
 */
public class NotInstitutionAdminException extends RuntimeException {

    public NotInstitutionAdminException(long institutionId, long userId) {
        super("User with id " + userId + " is not an admin of institution with id " + institutionId);
    }

    public NotInstitutionAdminException(String sub, long institutionId) {
        super("User with sub " + sub + " is not an admin of institution with id " + institutionId);
    }
    
}
