package ar.edu.itba.pf.statis.user.exception;

/** InvalidIdTokenException */
public class InvalidIdTokenException extends RuntimeException {

    public InvalidIdTokenException() {
        super(
                "The provided id token needs the following valid claims: "
                        + "sub, email, email_verified. ");
    }
}
