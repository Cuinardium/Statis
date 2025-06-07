package ar.edu.itba.pf.statis.institution.exception;

/** NotInstitutionCreatorException */
public class NotInstitutionCreatorException extends RuntimeException {

    public NotInstitutionCreatorException(long userId, long institutionId) {
        super(
                "User with ID "
                        + userId
                        + " is not the creator of institution with ID "
                        + institutionId);
    }
}
