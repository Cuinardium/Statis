package ar.edu.itba.pf.statis.training.absence.exception;

public class AlreadyAbsentException extends RuntimeException {

    public AlreadyAbsentException(long userId, long trainingId) {
        super("User with id " + userId + " is already absent in training with id " + trainingId);
    }
}
