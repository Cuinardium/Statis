package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;

import java.util.Optional;

public interface UserService {
    User createUser(CreateUserRequest userRequest, String sub);
    Optional<User> getUserById(long id, long requesterId);
    User updateUser(long id, UpdateUserRequest userRequest, long requesterId);

    // Internal
    Optional<User> getUserBySub(String sub);
    Optional<User> getUserByEmail(String email);
}
