package ar.edu.itba.pf.statis.training.absence;

import ar.edu.itba.pf.statis.team.membership.TeamMemberRepository;
import ar.edu.itba.pf.statis.team.membership.events.UserRemovedFromTeamEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Event listener for handling training absence related events.
 * 
 * When a user is removed from a team, this listener deletes the user's training absences
 * for trainings associated with that team, but only if the user is no longer a member
 * of any team that participates in those trainings.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TrainingAbsenceEventListener {

    private final TrainingAbsenceRepository trainingAbsenceRepository;
    private final TeamMemberRepository teamMemberRepository;

    /**
     * Handles the event when a user is removed from a team.
     * Deletes training absences for that user only if they are no longer a member
     * of any team that participates in the training.
     *
     * @param event The event containing user, team, and institution information
     */
    @EventListener
    @Transactional
    public void handleUserRemovedFromTeam(UserRemovedFromTeamEvent event) {
        long userId = event.getUserId();
        long teamId = event.getTeamId();
        long institutionId = event.getInstitutionId();

        log.debug("Handling user removed from team event: userId={}, teamId={}, institutionId={}", 
                userId, teamId, institutionId);

        // Find all absences for this user in trainings that involve the removed team
        List<TrainingAbsence> absencesToDelete = trainingAbsenceRepository
                .findByUserIdAndTrainingTemplateTeamsId(userId, teamId);

        for (TrainingAbsence absence : absencesToDelete) {
            long trainingId = absence.getId().getTrainingId();
            
            // Check if user is still a member of any other team in this training
            boolean isStillMember = teamMemberRepository
                    .existsByUserIdAndTrainingId(userId, trainingId);
            
            // Only delete absence if user is no longer a member of any team in this training
            if (!isStillMember) {
                trainingAbsenceRepository.delete(absence);
                log.debug("Deleted training absence: userId={}, trainingId={}", userId, trainingId);
            } else {
                log.debug("Keeping training absence: userId={}, trainingId={} (user still member of other team)", 
                        userId, trainingId);
            }
        }
    }
}