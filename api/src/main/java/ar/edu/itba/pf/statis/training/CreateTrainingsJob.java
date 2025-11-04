
package ar.edu.itba.pf.statis.training;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CreateTrainingsJob {

    private final TrainingService trainingService;

    public CreateTrainingsJob(TrainingService trainingService) {
        this.trainingService  = trainingService;
    }

    // Runs 2:00 AM every day
    @Scheduled(cron = "0 0 2 * * *")
    public void createFutureTrainings() {
        trainingService.createTrainings();
    }
}
