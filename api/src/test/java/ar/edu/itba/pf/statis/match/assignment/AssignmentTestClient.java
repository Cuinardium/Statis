package ar.edu.itba.pf.statis.match.assignment;

import ar.edu.itba.pf.statis.match.assignment.dto.AssignPlayerRequest;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentDto;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentQuery;
import ar.edu.itba.pf.statis.match.assignment.dto.AssignmentResponseDto;
import ar.edu.itba.pf.statis.match.dto.CreateMatchRequest;
import ar.edu.itba.pf.statis.match.dto.MatchDto;
import ar.edu.itba.pf.statis.testsupport.util.AssignmentSliceResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Component
public class AssignmentTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<AssignmentResponseDto> assignPlayerToMatch(
            String token, long institutionId, long teamId, long matchId, AssignPlayerRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/players",
                new HttpEntity<>(body, headers),
                AssignmentResponseDto.class);
    }

    public ResponseEntity<List<AssignmentDto>> getMatchPlayers(
            String token, long institutionId, long teamId, long matchId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/players";
        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {});
    }

    public ResponseEntity<AssignmentSliceResponse> getMatchPlayers(
            String token, long institutionId, long teamId, long matchId, AssignmentQuery query, Pageable pageable) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // Build URL with query parameters
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/players");

        // Add query parameters
        if (query.getUserId() != null) {
            builder.queryParam("userId", query.getUserId());
        }

        // Add pagination parameters
        builder.queryParam("page", pageable.getPageNumber());
        builder.queryParam("size", pageable.getPageSize());

        if (pageable.getSort().isSorted()) {
            pageable.getSort().forEach(order -> {
                builder.queryParam("sort", order.getProperty() + "," + order.getDirection());
            });
        }

        String url = builder.toUriString();

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {});
    }

    public ResponseEntity<String> getMatchPlayersRaw(
            String token, long institutionId, long teamId, long matchId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/players";
        return restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
    }

    public ResponseEntity<Void> removePlayerFromMatch(
            String token, long institutionId, long teamId, long matchId, long playerId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/players/" + playerId;
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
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
}