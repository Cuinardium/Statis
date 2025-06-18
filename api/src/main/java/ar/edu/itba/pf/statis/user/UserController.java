package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserIdentity;
import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserDto;
import ar.edu.itba.pf.statis.user.dto.UserIdentity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Users", description = "Endpoints for managing users")
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // =========================================================================
    // == [Root mapping: /users] ===============================================
    // =========================================================================

    /** POST */
    @Operation(summary = "Create a new user", description = "Creates a new user in the system, from request body and valid idtoken.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully. Returns the created user."),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid request body or invalid idToken"),
            @ApiResponse(responseCode = "403", description = "Forbidden - User email is not verified"),
            @ApiResponse(responseCode = "409", description = "Conflict - User with the same sub or email already exists")
    })
    @SecurityRequirement(name = "idTokenAuth")
    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @CurrentUserIdentity UserIdentity identity,
            @Valid @RequestBody CreateUserRequest request) {

        User user = userService.createUser(request, identity);

        UserDto userDto = UserDto.fromModel(user);

        return ResponseEntity.created(userDto.getUrl()).body(userDto);
    }

    // =========================================================================
    // == [Mapping: /users/{id}] ==============================================
    // ========================================================================

    /** GET */
    @Operation(summary = "Get user by ID", description = "Retrieves a user by their ID. Only the user themselves or "
            + "users of shared institutions can access this endpoint.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Not Found - User with the given ID does not exist or is not accessible by"
                    + " the requester")
    })
    @SecurityRequirement(name = "accessTokenAuth")
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<UserDto> getUser(
            @CurrentUserId Long currentUserId, @PathVariable long id) {
        return userService
                .getUserById(id, currentUserId)
                .map(UserDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================================================================
    // == [Mapping: /users/me] ==============================================
    // ========================================================================

    /** GET */
    @Operation(summary = "Get current user", description = "Retrieves the current authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Current user retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Not Found - Current user does not exist, use create user endpoint first")
    })
    @SecurityRequirement(name = "accessTokenAuth")
    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(@CurrentUserId Long currentUserId) {
        return userService
                .getUserById(currentUserId, currentUserId)
                .map(UserDto::fromModelWithLinks)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
