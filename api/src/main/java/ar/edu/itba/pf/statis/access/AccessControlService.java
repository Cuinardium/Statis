
package ar.edu.itba.pf.statis.access;

/**
 * AccessControlService
 */
public interface AccessControlService {

    boolean isAdmin(long userId, long institutionId);
    boolean isMember(long userId, long institutionId);
    boolean isCreator(long userId, long institutionId);

    boolean isInAnInstitution(long userId);
    boolean isInATeam(long userId);

    boolean sharesInstitution(long userId, long otherUserId);
}
