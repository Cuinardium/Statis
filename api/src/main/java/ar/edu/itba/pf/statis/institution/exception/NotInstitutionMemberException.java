package ar.edu.itba.pf.statis.institution.exception;

/**
 * NotInstitutionMemberException
 */
public class NotInstitutionMemberException extends RuntimeException {

    public NotInstitutionMemberException(long institutionId, long userId) {
        super("User with id " + userId + " is not an member of institution with id " + institutionId);
    }

    public NotInstitutionMemberException(String sub, long institutionId) {
        super("User with sub " + sub + " is not an member of institution with id " + institutionId);
    }
    
}
