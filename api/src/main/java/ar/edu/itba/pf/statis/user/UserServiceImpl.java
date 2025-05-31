package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserDto;
import ar.edu.itba.pf.statis.user.exception.UserAlreadyExistsException;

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
    public UserDto createUser(CreateUserRequest userRequest, String sub)
            throws UserAlreadyExistsException {
        if (userRepository.findBySub(sub).isPresent()) {
            throw new UserAlreadyExistsException(sub);
        }

        User user = new User(sub, userRequest.getName(), userRequest.getEmail());
        user = userRepository.save(user);
        return UserDto.fromModel(user);
    }

    @Override
    public Optional<UserDto> getUserById(Long id) {
        return userRepository.findById(id).map(UserDto::fromModel);
    }

    @Override
    public Optional<UserDto> getUserBySub(String sub) {
        return userRepository.findBySub(sub).map(UserDto::fromModel);
    }
}
