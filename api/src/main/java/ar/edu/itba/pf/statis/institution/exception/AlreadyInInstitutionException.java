package ar.edu.itba.pf.statis.institution.exception;

/**
 * AlreadyInInstitutionException
 */
public class AlreadyInInstitutionException extends RuntimeException {

    public AlreadyInInstitutionException(long userId) {
        super("User with ID " + userId + " is already in an institution");
    }

    public AlreadyInInstitutionException(long userId, long institutionId) {
        super("User with ID " + userId + " is already in institution with ID " + institutionId);
    }
}
