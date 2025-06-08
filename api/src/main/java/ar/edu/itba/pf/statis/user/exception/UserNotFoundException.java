package ar.edu.itba.pf.statis.user.exception;

/**
 * UserNotFoundException
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(long id) {
        super("User with id " + id + " not found");
    }

    public UserNotFoundException(String sub) {
        super("User with sub: " + sub + " not found, but bearer token is valid");
    }
}
