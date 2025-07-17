package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserIdentity;

import java.util.Optional;

public interface UserService {
    /**
     * Creates a new user and links it to the OAuth2 identity.
     *
     * @param createUserRequest The user creation data (domain data).
     * @param identity The OAuth2 identity information (from JWT token), containing all user info provided by the authentication provider. This is used to link the domain user to the OAuth user.
     * @return The created User entity.
     * @throws ar.edu.itba.pf.statis.user.exception.UserAlreadyExistsException if a user with the same sub or email already exists.
     */
    User createUser(CreateUserRequest createUserRequest, UserIdentity identity);

    /**
     * Retrieves a user by ID.
     * @param userId The ID of the user to retrieve.
     * @param requesterId The ID of the user making the request.
     * @return An Optional containing the User if found.
     */
    Optional<User> getUserById(long userId, long requesterId);

    /**
     * Retrieves a user by their subject identifier (internal use only).
     * @param sub The subject identifier (sub) of the user.
     * @return An Optional containing the User if found.
     */
    Optional<User> getUserBySub(String sub);

    /**
     * Retrieves a user by their email address (internal use only).
     * @param email The email address of the user.
     * @return An Optional containing the User if found.
     */
    Optional<User> getUserByEmail(String email);
}

