package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserIdentity;

import java.util.Optional;

public interface UserService {
    User createUser(CreateUserRequest userRequest, UserIdentity identity);
    Optional<User> getUserById(long id, long requesterId);

    // Internal
    Optional<User> getUserBySub(String sub);
    Optional<User> getUserByEmail(String email);
}
