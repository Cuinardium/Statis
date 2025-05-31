package ar.edu.itba.pf.statis.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import ar.edu.itba.pf.statis.user.User;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String sub;
    private String name;
    private String email;


    public final static UserDto fromModel(User user) {
        if (user == null) {
            return null;
        }
        return new UserDto(user.getId(), user.getSub(), user.getName(), user.getEmail());
    }
}
