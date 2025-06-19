package ar.edu.itba.pf.statis.invitation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import ar.edu.itba.pf.statis.invitation.dto.CreateInvitationRequest;
import ar.edu.itba.pf.statis.invitation.dto.InvitationDto;
import ar.edu.itba.pf.statis.invitation.dto.UpdateInvitationRequest;
import ar.edu.itba.pf.statis.testsupport.util.SliceResponse;

@Component
public class InvitationTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<SliceResponse<InvitationDto>> getInvitations(
            String token, String queryParams) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/invitations" + queryParams;

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<InvitationDto> postInvitation(
            String token, CreateInvitationRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/invitations", new HttpEntity<>(body, headers), InvitationDto.class);
    }

    public ResponseEntity<String> postInvitationRaw(String token, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity(
                "/invitations", new HttpEntity<>(json, headers), String.class);
    }

    public ResponseEntity<InvitationDto> getInvitation(String token, long invitationId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(
                "/invitations/" + invitationId, HttpMethod.GET, entity, InvitationDto.class);
    }

    public ResponseEntity<InvitationDto> patchInvitation(
            String token, long invitationId, UpdateInvitationRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateInvitationRequest> entity = new HttpEntity<>(body, headers);
        return restTemplate.exchange(
                "/invitations/" + invitationId, HttpMethod.PATCH, entity, InvitationDto.class);
    }

    public ResponseEntity<String> patchInvitationRaw(String token, long invitationId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(json, headers);
        return restTemplate.exchange(
                "/invitations/" + invitationId, HttpMethod.PATCH, entity, String.class);
    }

    public ResponseEntity<Void> deleteInvitation(String token, long invitationId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(
                "/invitations/" + invitationId, HttpMethod.DELETE, entity, Void.class);
    }
}
