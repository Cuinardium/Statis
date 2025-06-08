package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.common.config.resolvers.CurrentUserId;
import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateUserRequest request) {
        String sub = jwt.getSubject();
        User user = userService.createUser(request, sub);

        UserDto userDto = UserDto.fromModel(user);

        return ResponseEntity.created(userDto.getUrl()).body(userDto);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<UserDto> getUser(@CurrentUserId Long currentUserId, @PathVariable long id) {
        return userService
                .getUserById(id, currentUserId)
                .map(UserDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(@CurrentUserId Long currentUserId) {
        return userService
                .getUserById(currentUserId, currentUserId)
                .map(UserDto::fromModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
