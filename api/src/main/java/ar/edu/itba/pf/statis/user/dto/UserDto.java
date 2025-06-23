package ar.edu.itba.pf.statis.user.dto;

import ar.edu.itba.pf.statis.user.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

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

    private URI institutionUrl;
    private List<URI> teamUrls;

    public static final UserDto fromModel(User user) {
        if (user == null) {
            return null;
        }

        URI url =
                ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path("/users/{id}")
                        .buildAndExpand(user.getId())
                        .toUri();

        UserDto userDto = new UserDto();

        userDto.setId(user.getId());
        userDto.setSub(user.getSub());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());
        userDto.setBirthDate(user.getBirthDate());

        userDto.setUrl(url);

        return userDto;
    }

    public static final UserDto fromModelWithLinks(User user) {
        UserDto userDto = fromModel(user);
        if (userDto == null) {
            return null;
        }

        if (user.getMembership() != null) {
            long institutionId = user.getMembership().getId().getInstitutionId();
            userDto.setInstitutionUrl(
                    ServletUriComponentsBuilder.fromCurrentContextPath()
                            .path("/institutions/{id}")
                            .buildAndExpand(institutionId)
                            .toUri());

            if (user.getTeamMemberships() != null) {
                List<URI> teamUrls =
                        user.getTeamMemberships().stream()
                                .map(
                                        teamMembership ->
                                                ServletUriComponentsBuilder.fromCurrentContextPath()
                                                        .path(
                                                                "/institutions/{institutionId}/teams/{id}")
                                                        .buildAndExpand(
                                                                institutionId,
                                                                teamMembership.getId().getTeamId())
                                                        .toUri())
                                .toList();
                userDto.setTeamUrls(teamUrls);
            }
        }

        return userDto;
    }
}
