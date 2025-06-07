package ar.edu.itba.pf.statis.institution.exception;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;

/** ForbiddenRoleDeleteException */
public class ForbiddenMemberDeleteException extends RuntimeException {

    public ForbiddenMemberDeleteException(long userId, long requesterId, InstitutionRole role) {
        super(
                String.format(
                        "User %d cannot be deleted by user %d with role %s",
                        userId, requesterId, role));
    }
}
