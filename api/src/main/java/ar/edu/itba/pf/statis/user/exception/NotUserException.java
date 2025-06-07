package ar.edu.itba.pf.statis.user.exception;

/** NotUserException */
public class NotUserException extends RuntimeException {

    public NotUserException(long requesterId, long userId) {
        super(
                "User with id "
                        + requesterId
                        + " tried to access user data of user with id "
                        + userId);
    }
}
