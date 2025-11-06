package ar.edu.itba.pf.statis.training.absence;

import ar.edu.itba.pf.statis.training.absence.dto.CreateTrainingAbsenceRequest;
import ar.edu.itba.pf.statis.training.absence.dto.TrainingAbsenceDto;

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
public class TrainingAbsenceTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<TrainingAbsenceDto> postTrainingAbsence(
            String token, long institutionId, long trainingId, CreateTrainingAbsenceRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/trainings/" + trainingId + "/absences",
                new HttpEntity<>(body, headers),
                TrainingAbsenceDto.class);
    }

    public ResponseEntity<String> postTrainingAbsenceRaw(String token, long institutionId, long trainingId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/trainings/" + trainingId + "/absences",
                new HttpEntity<>(json, headers),
                String.class);
    }

    public ResponseEntity<Void> deleteTrainingAbsence(String token, long institutionId, long trainingId, long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/trainings/" + trainingId + "/absences/" + userId;
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }

    public ResponseEntity<List<TrainingAbsenceDto>> getTrainingAbsences(
            String token, long institutionId, long trainingId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/trainings/" + trainingId + "/absences";

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<String> getTrainingAbsencesRaw(String token, long institutionId, long trainingId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/trainings/" + trainingId + "/absences";

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, String.class);
    }
}