package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.access.AccessControlService;
import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserIdentity;
import ar.edu.itba.pf.statis.user.exception.UserAlreadyExistsException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final AccessControlService accessControlService;

    @Autowired
    public UserServiceImpl(
            UserRepository userRepository, AccessControlService accessControlService) {
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
    }

    @Override
    @Transactional
    public User createUser(CreateUserRequest userRequest, UserIdentity identity) {
        String sub = identity.getSub();
        String email = identity.getEmail();

        if (userRepository.findBySub(sub).isPresent()
                || userRepository.findByEmail(email).isPresent()) {
            throw new UserAlreadyExistsException(sub);
        }

        User user = new User(sub, userRequest.getName(), email, userRequest.getBirthDate());
        user = userRepository.save(user);

        return user;
    }

    @Override
    public Optional<User> getUserById(long id, long requesterId) {
        if (id != requesterId && !accessControlService.sharesInstitution(id, requesterId)) {
            return Optional.empty();
        }

        return userRepository.findById(id);
    }

    @Override
    public Optional<User> getUserBySub(String sub) {
        return userRepository.findBySub(sub);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
