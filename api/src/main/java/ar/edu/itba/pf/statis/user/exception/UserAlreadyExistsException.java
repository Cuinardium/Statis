package ar.edu.itba.pf.statis.user.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String sub) {
        super("A user with sub '" + sub + "' already exists.");
    }
}
