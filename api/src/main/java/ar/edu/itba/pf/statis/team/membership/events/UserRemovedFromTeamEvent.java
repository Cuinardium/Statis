package ar.edu.itba.pf.statis.team.membership.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event fired when a user is removed from a team.
 * This event can be used by other services to react to team member removals,
 * such as removing the user's training absences for that team.
 */
@Getter
public class UserRemovedFromTeamEvent extends ApplicationEvent {

    private final long userId;
    private final long teamId;
    private final long institutionId;

    public UserRemovedFromTeamEvent(Object source, long userId, long teamId, long institutionId) {
        super(source);
        this.userId = userId;
        this.teamId = teamId;
        this.institutionId = institutionId;
    }
}