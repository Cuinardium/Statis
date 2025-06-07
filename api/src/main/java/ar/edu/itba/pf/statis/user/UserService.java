package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserDto;

import java.util.Optional;

public interface UserService {
    UserDto createUser(CreateUserRequest userRequest, String sub);

    Optional<UserDto> getUserById(Long id);

    Optional<UserDto> getUserBySub(String sub);
}
