package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.UserDto;

import java.util.Optional;

public interface UserService {
    UserDto createUser(String name);
    Optional<UserDto> getUserById(Long id);
}
