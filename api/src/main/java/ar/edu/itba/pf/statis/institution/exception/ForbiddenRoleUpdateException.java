package ar.edu.itba.pf.statis.institution.exception;

import ar.edu.itba.pf.statis.institution.membership.InstitutionRole;

/** ForbiddenRoleUpdateException */
public class ForbiddenRoleUpdateException extends RuntimeException {

    public ForbiddenRoleUpdateException(
            long requesterId, long userId, InstitutionRole currentRole, InstitutionRole newRole) {
        super(
                String.format(
                        "User %d cannot change user %d's role from %s to %s",
                        requesterId, userId, currentRole, newRole));
    }
}
