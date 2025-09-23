
package ar.edu.itba.pf.statis.access;

/**
 * AccessControlService
 */
public interface AccessControlService {

    /**
     * Checks if the user is an admin or creator of the specified institution.
     * @param userId The ID of the user to check.
     * @param institutionId The ID of the institution.
     * @return true if the user is an admin or creator of the institution, false otherwise.
     */
    boolean isAdmin(long userId, long institutionId);

    /**
     * Checks if the user is a member of the specified institution.
     * @param userId The ID of the user to check.
     * @param institutionId The ID of the institution.
     * @return true if the user is a member of the institution, false otherwise.
     */
    boolean isMember(long userId, long institutionId);

    /**
     * Checks if the user is the creator of the specified institution.
     * @param userId The ID of the user to check.
     * @param institutionId The ID of the institution.
     * @return true if the user is the creator of the institution, false otherwise.
     */
    boolean isCreator(long userId, long institutionId);

    /**
     * Checks if the user is a member of any institution.
     * @param userId The ID of the user to check.
     * @return true if the user is a member of any institution, false otherwise.
     */
    boolean isInAnInstitution(long userId);

    /**
     * Checks if the user is a member of any team.
     * @param userId The ID of the user to check.
     * @return true if the user is a member of any team, false otherwise.
     */
    boolean isInATeam(long userId);

    /**
     * Checks if two users share membership in any institution.
     * @param userId The ID of the first user.
     * @param otherUserId The ID of the second user.
     * @return true if both users are members of the same institution, false otherwise.
     */
    boolean sharesInstitution(long userId, long otherUserId);

    /**
     * Checks if the user is a member of the specified team.
     * @param userId The ID of the user to check.
     * @param teamId The ID of the team.
     * @return true if the user is a member of the team, false otherwise.
     */
    boolean isTeamMember(long userId, long teamId);

    /**
     * Checks if the user is assigned to the specified match.
     * @param userId The ID of the user to check.
     * @param matchId the ID of the match.
     * @return true if the user is assigned to the match, false otherwise.
     */
    boolean isAssigned(long userId, long matchId);
}

