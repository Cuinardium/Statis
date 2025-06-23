package ar.edu.itba.pf.statis.team;

import ar.edu.itba.pf.statis.team.dto.CreateTeamRequest;
import ar.edu.itba.pf.statis.team.dto.TeamDto;
import ar.edu.itba.pf.statis.team.dto.UpdateTeamRequest;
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

@Component
public class TeamTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<SliceResponse<TeamDto>> getTeams(
            String token, long institutionId, String queryParams) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams" + queryParams;

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<TeamDto> postTeam(
            String token, long institutionId, CreateTeamRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/teams",
                new HttpEntity<>(body, headers),
                TeamDto.class);
    }

    public ResponseEntity<String> postTeamRaw(String token, long institutionId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/teams",
                new HttpEntity<>(json, headers),
                String.class);
    }

    public ResponseEntity<TeamDto> getTeam(String token, long institutionId, long teamId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId;
        return restTemplate.exchange(url, HttpMethod.GET, entity, TeamDto.class);
    }

    public ResponseEntity<TeamDto> putTeam(
            String token, long institutionId, long teamId, UpdateTeamRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.exchange(
                "/institutions/" + institutionId + "/teams/" + teamId,
                HttpMethod.PUT,
                new HttpEntity<>(body, headers),
                TeamDto.class);
    }

    public ResponseEntity<String> putTeamRaw(
            String token, long institutionId, long teamId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.exchange(
                "/institutions/" + institutionId + "/teams/" + teamId,
                HttpMethod.PUT,
                new HttpEntity<>(json, headers),
                String.class);
    }

    public ResponseEntity<Void> deleteTeam(String token, long institutionId, long teamId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId;
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }
}
