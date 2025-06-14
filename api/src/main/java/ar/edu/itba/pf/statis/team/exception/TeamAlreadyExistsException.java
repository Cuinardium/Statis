
package ar.edu.itba.pf.statis.team.exception;

/**
 * TeamAlreadyExists
 */
public class TeamAlreadyExistsException extends RuntimeException {

    public TeamAlreadyExistsException(String teamName, Long institutionId) {
        super("Team with name '" + teamName + "' already exists in institution with id " + institutionId);
    }
}
