package ar.edu.itba.pf.statis.match;

import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.MatchDto;
import ar.edu.itba.pf.statis.match.dto.UpdateMatchRequest;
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
public class MatchTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<SliceResponse<MatchDto>> getMatches(
            String token, long institutionId, long teamId, String queryParams) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches" + queryParams;

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<MatchDto> postMatch(
            String token, long institutionId, long teamId, CreateMatchRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/teams/" + teamId + "/matches",
                new HttpEntity<>(body, headers),
                MatchDto.class);
    }

    public ResponseEntity<String> postMatchRaw(String token, long institutionId, long teamId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/teams/" + teamId + "/matches",
                new HttpEntity<>(json, headers),
                String.class);
    }

    public ResponseEntity<MatchDto> getMatch(String token, long institutionId, long teamId, long matchId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId;
        return restTemplate.exchange(url, HttpMethod.GET, entity, MatchDto.class);
    }

    public ResponseEntity<MatchDto> putMatch(
            String token, long institutionId, long teamId, long matchId, UpdateMatchRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.exchange(
                "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId,
                HttpMethod.PUT,
                new HttpEntity<>(body, headers),
                MatchDto.class);
    }

    public ResponseEntity<String> putMatchRaw(
            String token, long institutionId, long teamId, long matchId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.exchange(
                "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId,
                HttpMethod.PUT,
                new HttpEntity<>(json, headers),
                String.class);
    }

    public ResponseEntity<Void> deleteMatch(String token, long institutionId, long teamId, long matchId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId;
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }
}