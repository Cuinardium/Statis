package ar.edu.itba.pf.statis.institution;

import ar.edu.itba.pf.statis.institution.dto.CreateInstitutionRequest;
import ar.edu.itba.pf.statis.institution.dto.InstitutionDto;
import ar.edu.itba.pf.statis.institution.dto.UpdateInstitutionRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class InstitutionTestClient {

    @Autowired
    TestRestTemplate restTemplate;

    public ResponseEntity<InstitutionDto> postInstitution(
            String token, CreateInstitutionRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions", new HttpEntity<>(request, headers), InstitutionDto.class);
    }

    public ResponseEntity<String> postInstitutionRaw(String token, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions", new HttpEntity<>(json, headers), String.class);
    }

    public ResponseEntity<InstitutionDto> getInstitution(String token, long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(
                "/institutions/" + id, HttpMethod.GET, entity, InstitutionDto.class);
    }

    public ResponseEntity<InstitutionDto> putInstitution(
            String token, long id, UpdateInstitutionRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateInstitutionRequest> entity = new HttpEntity<>(body, headers);
        return restTemplate.exchange(
                "/institutions/" + id, HttpMethod.PUT, entity, InstitutionDto.class);
    }

    public ResponseEntity<String> putInstitutionRaw(String token, long id, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(json, headers);
        return restTemplate.exchange("/institutions/" + id, HttpMethod.PUT, entity, String.class);
    }
}
