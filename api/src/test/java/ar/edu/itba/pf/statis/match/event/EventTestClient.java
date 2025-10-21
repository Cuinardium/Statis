package ar.edu.itba.pf.statis.match.event;

import ar.edu.itba.pf.statis.match.event.dto.CreateEventRequest;
import ar.edu.itba.pf.statis.match.event.dto.EventDto;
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
public class EventTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<SliceResponse<EventDto>> getEvents(
            String token, long institutionId, long teamId, long matchId, String queryParams) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/events" + queryParams;

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<EventDto> postEvent(
            String token, long institutionId, long teamId, long matchId, CreateEventRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/events",
                new HttpEntity<>(body, headers),
                EventDto.class);
    }

    public ResponseEntity<String> postEventRaw(String token, long institutionId, long teamId, long matchId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/events",
                new HttpEntity<>(json, headers),
                String.class);
    }

    public ResponseEntity<EventDto> getEvent(String token, long institutionId, long teamId, long matchId, long eventId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/events/" + eventId;
        return restTemplate.exchange(url, HttpMethod.GET, entity, EventDto.class);
    }

    public ResponseEntity<EventDto> putEvent(
            String token, long institutionId, long teamId, long matchId, long eventId, CreateEventRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateEventRequest> entity = new HttpEntity<>(body, headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/events/" + eventId;
        return restTemplate.exchange(url, HttpMethod.PUT, entity, EventDto.class);
    }

    public ResponseEntity<Void> deleteEvent(String token, long institutionId, long teamId, long matchId, long eventId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/matches/" + matchId + "/events/" + eventId;
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }
}
