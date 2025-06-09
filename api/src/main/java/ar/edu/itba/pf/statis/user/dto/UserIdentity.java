
package ar.edu.itba.pf.statis.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * UserIdentity
 */
@Data
@AllArgsConstructor
public class UserIdentity {
    private final String sub;
    private final String email;
}
