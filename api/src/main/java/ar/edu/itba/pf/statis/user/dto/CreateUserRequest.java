package ar.edu.itba.pf.statis.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "Name must not be blank")
    private String name;


    @NotBlank(message = "email must not be blank")
    private String email;
}
