package ar.edu.itba.pf.statis.user.exception;

/** UserNotFoundException */
public class UserNotFoundException extends RuntimeException {

    private UserNotFoundException(String message) {
        super(message);
    }

    public static UserNotFoundException byId(long id) {
        return new UserNotFoundException("User with id " + id + " not found");
    }

    public static UserNotFoundException bySub(String sub) {
        return new UserNotFoundException(
                "User with sub: " + sub + " not found, but bearer token is valid");
    }

    public static UserNotFoundException byEmail(String email) {
        return new UserNotFoundException("User with email: " + email + " not found");
    }
}
