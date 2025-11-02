
package ar.edu.itba.pf.statis.training.exception;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class TrainingTemplateConflictException extends RuntimeException {

    public TrainingTemplateConflictException(DayOfWeek day, LocalTime time) {
        super("Training conflicts in day " + day + " time " + time);

    }

}
