
package ar.edu.itba.pf.statis.training.exception;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class TrainingTemplateConflictException extends RuntimeException {

    public TrainingTemplateConflictException(long id, DayOfWeek day, LocalTime time) {
        super("Training conflicts with training with id " + id + " in day " + day + " time " + time);

    }

}
