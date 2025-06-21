package ar.edu.itba.pf.statis.team.membership;

import ar.edu.itba.pf.statis.team.membership.dto.CreateTeamMemberRequest;
import ar.edu.itba.pf.statis.team.membership.dto.TeamMemberDto;
import ar.edu.itba.pf.statis.team.membership.dto.UpdateTeamMemberRequest;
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

/** TeamMemberTestClient */
@Component
public class TeamMemberTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<SliceResponse<TeamMemberDto>> getMembers(
            String token, long institutionId, long teamId, String params) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        String url = String.format("/institutions/%d/teams/%d/members%s", institutionId, teamId, params);

        return restTemplate.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<SliceResponse<TeamMemberDto>> getPage(
            String token, long institutionId, long teamId, int page, int size) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        String url = String.format(
                "/institutions/%d/teams/%d/members?page=%d&size=%d",
                institutionId, teamId, page, size);

        return restTemplate.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<>() {
                });
    }

    public ResponseEntity<TeamMemberDto> post(
            String token, long institutionId, long teamId, CreateTeamMemberRequest request) {

        String url = String.format("/institutions/%d/teams/%d/members", institutionId, teamId);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CreateTeamMemberRequest> entity = new HttpEntity<>(request, headers);

        return restTemplate.exchange(url, HttpMethod.POST, entity, TeamMemberDto.class);
    }

    public ResponseEntity<TeamMemberDto> getById(
            String token, long institutionId, long teamId, long memberId) {

        String url = String.format(
                "/institutions/%d/teams/%d/members/%d", institutionId, teamId, memberId);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(url, HttpMethod.GET, entity, TeamMemberDto.class);
    }

    public ResponseEntity<TeamMemberDto> put(
            String token,
            long institutionId,
            long teamId,
            long memberId,
            UpdateTeamMemberRequest request) {
        String url = String.format(
                "/institutions/%d/teams/%d/members/%d", institutionId, teamId, memberId);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<UpdateTeamMemberRequest> entity = new HttpEntity<>(request, headers);
        return restTemplate.exchange(url, HttpMethod.PUT, entity, TeamMemberDto.class);
    }

    public ResponseEntity<Void> delete(
            String token, long institutionId, long teamId, long memberId) {
        String url = String.format(
                "/institutions/%d/teams/%d/members/%d", institutionId, teamId, memberId);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(url, HttpMethod.DELETE, entity, Void.class);
    }
}
