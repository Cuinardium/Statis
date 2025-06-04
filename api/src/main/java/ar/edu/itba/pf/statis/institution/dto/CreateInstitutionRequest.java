package ar.edu.itba.pf.statis.institution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** CreateInstitutionRequest */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateInstitutionRequest {

    @NotBlank(message = "Name must not be blank")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;
}
