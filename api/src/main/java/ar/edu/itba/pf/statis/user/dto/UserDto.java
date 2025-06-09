package ar.edu.itba.pf.statis.user.dto;

import ar.edu.itba.pf.statis.user.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String sub;
    private String name;
    private String email;
    private LocalDate birthDate;

    // Links
    private URI url;

    public static final UserDto fromModel(User user) {
        if (user == null) {
            return null;
        }

        URI url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/users/{id}")
                .buildAndExpand(user.getId())
                .toUri();

        return new UserDto(
                user.getId(),
                user.getSub(),
                user.getName(),
                user.getEmail(),
                user.getBirthDate(),
                url);
    }
}
