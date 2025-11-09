package ar.edu.itba.pf.statis.institution.membership.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event fired when a user is added to an institution.
 * This event can be used by other services to react to user additions,
 * such as canceling other pending invitations for the user.
 */
@Getter
public class UserAddedToInstitutionEvent extends ApplicationEvent {

    private final long userId;
    private final long institutionId;

    public UserAddedToInstitutionEvent(Object source, long userId, long institutionId) {
        super(source);
        this.userId = userId;
        this.institutionId = institutionId;
    }
}
