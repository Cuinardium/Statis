
package ar.edu.itba.pf.statis.training.exception;

public class TrainingTemplateNotFoundException extends RuntimeException {

    public TrainingTemplateNotFoundException(long templateId) {
        super("Training Template not found with id " + templateId);
    }
}
