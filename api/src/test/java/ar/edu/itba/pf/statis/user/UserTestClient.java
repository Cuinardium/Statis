package ar.edu.itba.pf.statis.user;

import ar.edu.itba.pf.statis.user.dto.CreateUserRequest;
import ar.edu.itba.pf.statis.user.dto.UserDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class UserTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<UserDto> postUser(String token, CreateUserRequest body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity("/users", new HttpEntity<>(body, headers), UserDto.class);
    }

    public ResponseEntity<String> postUserRaw(String token, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return restTemplate.postForEntity("/users", new HttpEntity<>(json, headers), String.class);
    }

    public ResponseEntity<UserDto> get(String token, long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate.exchange("/users/" + id, HttpMethod.GET, entity, UserDto.class);
    }

    public ResponseEntity<UserDto> getMe(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate.exchange("/users/me", HttpMethod.GET, entity, UserDto.class);
    }

    public ResponseEntity<String> getMeWithoutToken() {
        return restTemplate.getForEntity("/users/me", String.class);
    }
}
