package ar.edu.itba.pf.statis.institution.exception;

/** InstitutionNotFoundException */
public class InstitutionNotFoundException extends RuntimeException {

    public InstitutionNotFoundException(long id) {
        super("Institution with id " + id + " not found");
    }
}
