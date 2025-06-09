package ar.edu.itba.pf.statis.user.exception;

/** UserNotVerifiedException */
public class UserNotVerifiedException extends RuntimeException {

    public UserNotVerifiedException(String email) {
        super(
                String.format(
                        "User with email %s is not verified. Please verify your email before"
                                + " proceeding.",
                        email));
    }
}
