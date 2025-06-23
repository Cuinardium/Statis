package ar.edu.itba.pf.statis.institution.membership;

import ar.edu.itba.pf.statis.institution.membership.dto.InstitutionMemberDto;
import ar.edu.itba.pf.statis.institution.membership.dto.UpdateInstitutionMemberRequest;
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

/** InstitutionMemberTestClient */
@Component
public class InstitutionMemberTestClient {

    @Autowired private TestRestTemplate restTemplate;

    public ResponseEntity<SliceResponse<InstitutionMemberDto>> getMembers(
            String token, long institutionId, String queryParams) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/members" + queryParams;

        return restTemplate.exchange(
                url, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {});
    }

    public ResponseEntity<SliceResponse<InstitutionMemberDto>> getPage(
            String token, long institutionId, int page, int size) {
        String query = "?page=" + page + "&size=" + size;
        return getMembers(token, institutionId, query);
    }

    public ResponseEntity<InstitutionMemberDto> getMember(
            String token, long institutionId, long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/members/" + userId;

        return restTemplate.exchange(url, HttpMethod.GET, entity, InstitutionMemberDto.class);
    }

    public ResponseEntity<InstitutionMemberDto> patchMember(
            String token, long institutionId, long userId, UpdateInstitutionMemberRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        String url = "/institutions/" + institutionId + "/members/" + userId;

        return restTemplate.exchange(url, HttpMethod.PATCH, entity, InstitutionMemberDto.class);
    }

    public ResponseEntity<String> patchMemberRaw(
            String token, long institutionId, long userId, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(json, headers);
        String url = "/institutions/" + institutionId + "/members/" + userId;

        return restTemplate.exchange(url, HttpMethod.PATCH, entity, String.class);
    }

    public ResponseEntity<Void> deleteMember(String token, long institutionId, long targetUserId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return restTemplate.exchange(
                "/institutions/" + institutionId + "/members/" + targetUserId,
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                Void.class);
    }
}
