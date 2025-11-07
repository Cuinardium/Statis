package ar.edu.itba.pf.statis.training.exception;

public class TrainingNotFoundException extends RuntimeException {
    
    public TrainingNotFoundException(long trainingId) {
        super(String.format("Training with ID %d not found", trainingId));
    }
}