package ar.edu.itba.pf.statis.institution.dto;

import java.net.URI;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import ar.edu.itba.pf.statis.institution.Institution;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** InstitutionDto */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstitutionDto {

    private long id;
    private String name;

    // Links
    private URI url; 

    public static InstitutionDto fromModel(Institution institution) {

        URI url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/institutions/{id}")
                .buildAndExpand(institution.getId())
                .toUri();
        
        return new InstitutionDto(institution.getId(), institution.getName(), url);
    }
}
