package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDto createUser(String name) {
        User user = new User(name);
        user = userRepository.save(user);
        return toDto(user);
    }

    @Override
    public Optional<UserDto> getUserById(Long id) {
        return userRepository.findById(id).map(this::toDto);
    }

    private UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getName());
    }
}
