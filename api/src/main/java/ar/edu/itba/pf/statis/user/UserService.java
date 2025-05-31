package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserDto;
import ar.edu.itba.pf.statis.user.exception.UserAlreadyExistsException;

import java.util.Optional;

public interface UserService {
    UserDto createUser(CreateUserRequest userRequest, String sub) throws UserAlreadyExistsException;
    Optional<UserDto> getUserById(Long id);
    Optional<UserDto> getUserBySub(String sub);
}
