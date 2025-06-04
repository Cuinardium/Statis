package ar.edu.itba.pf.statis.institution.dto;

import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateInstitutionRequest {

    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;
}
