package ar.edu.itba.pf.statis.stat;

import ar.edu.itba.pf.statis.stat.dto.MatchAssignmentStatsDto;
import ar.edu.itba.pf.statis.stat.dto.MatchStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamMemberStatsDto;
import ar.edu.itba.pf.statis.stat.dto.TeamStatsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class StatTestClient {

    @Autowired
    private TestRestTemplate restTemplate;

    public ResponseEntity<TeamStatsDto> getTeamStats(String token, long institutionId, long teamId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url = "/institutions/" + institutionId + "/teams/" + teamId + "/stats";
        return restTemplate.exchange(url, HttpMethod.GET, entity, TeamStatsDto.class);
    }

    public ResponseEntity<TeamMemberStatsDto> getTeamMemberStats(
            String token, long institutionId, long teamId, long memberId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url =
                "/institutions/"
                        + institutionId
                        + "/teams/"
                        + teamId
                        + "/members/"
                        + memberId
                        + "/stats";
        return restTemplate.exchange(url, HttpMethod.GET, entity, TeamMemberStatsDto.class);
    }

    public ResponseEntity<MatchStatsDto> getMatchStats(
            String token, long institutionId, long teamId, long matchId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url =
                "/institutions/"
                        + institutionId
                        + "/teams/"
                        + teamId
                        + "/matches/"
                        + matchId
                        + "/stats";
        return restTemplate.exchange(url, HttpMethod.GET, entity, MatchStatsDto.class);
    }

    public ResponseEntity<MatchAssignmentStatsDto> getMatchAssignmentStats(
            String token, long institutionId, long teamId, long matchId, long playerId) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        String url =
                "/institutions/"
                        + institutionId
                        + "/teams/"
                        + teamId
                        + "/matches/"
                        + matchId
                        + "/assignments/"
                        + playerId
                        + "/stats";
        return restTemplate.exchange(url, HttpMethod.GET, entity, MatchAssignmentStatsDto.class);
    }
}