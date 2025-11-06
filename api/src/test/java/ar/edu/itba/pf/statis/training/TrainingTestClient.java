package ar.edu.itba.pf.statis.training;

import ar.edu.itba.pf.statis.training.dto.CreateTrainingTemplateRequest;
import ar.edu.itba.pf.statis.training.dto.TrainingDto;
import ar.edu.itba.pf.statis.training.dto.TrainingTemplateDto;
import ar.edu.itba.pf.statis.testsupport.util.SliceResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrainingTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<SliceResponse<TrainingDto>> getTrainings(
            String token, long institutionId, String queryParams) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/trainings" + queryParams;

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<TrainingTemplateDto> postTrainingTemplate(
            String token, long institutionId, CreateTrainingTemplateRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/training-templates",
                new HttpEntity<>(body, headers),
                TrainingTemplateDto.class);
    }

    public ResponseEntity<String> postTrainingTemplateRaw(String token, long institutionId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/training-templates",
                new HttpEntity<>(json, headers),
                String.class);
    }

    public ResponseEntity<List<TrainingTemplateDto>> getTrainingTemplates(
            String token, long institutionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/training-templates";

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<String> getTrainingTemplatesRaw(String token, long institutionId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/training-templates";

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class);
    }

    public ResponseEntity<Void> deleteTrainingTemplate(String token, long institutionId, long templateId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/training-templates/" + templateId;
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }
}