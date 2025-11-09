package ar.edu.itba.pf.statis.institution.membership.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event fired when a user is removed from an institution.
 * This event can be used by other services to react to user removals,
 * such as removing the user from all teams within the institution.
 */
@Getter
public class UserRemovedFromInstitutionEvent extends ApplicationEvent {

    private final long userId;
    private final long institutionId;

    public UserRemovedFromInstitutionEvent(Object source, long userId, long institutionId) {
        super(source);
        this.userId = userId;
        this.institutionId = institutionId;
    }
}