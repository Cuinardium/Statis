package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserDto;
import ar.edu.itba.pf.statis.user.exception.UserAlreadyExistsException;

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
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateUserRequest request)
            throws UserAlreadyExistsException {
        String sub = jwt.getSubject();
        UserDto user = userService.createUser(request, sub);
        return ResponseEntity.created(user.getUrl()).body(user);
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<UserDto> getUser(@PathVariable long id) {
        return userService
                .getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        String sub = jwt.getSubject();
        return userService
                .getUserBySub(sub)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
